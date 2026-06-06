package com.book.management.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.common.JwtUtils;
import com.book.management.dto.LoginDTO;
import com.book.management.entity.User;
import com.book.management.entity.UserLevel;
import com.book.management.mapper.UserLevelMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.impl.AuthServiceImpl;
import com.book.management.vo.LoginVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("认证服务单元测试")
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserLevelMapper userLevelMapper;

    @InjectMocks
    private AuthServiceImpl authService;

    private LoginDTO loginDTO;
    private User testUser;
    private UserLevel testUserLevel;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("123456");

        testUserLevel = new UserLevel();
        testUserLevel.setId(1L);
        testUserLevel.setLevelName("青铜会员");
        testUserLevel.setLevelCode("BRONZE");

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("admin");
        testUser.setPassword("encodedPassword");
        testUser.setNickname("管理员");
        testUser.setRole("ADMIN");
        testUser.setPoints(100);
        testUser.setLevelId(1L);
        testUser.setCreateTime(LocalDateTime.now());
        testUser.setUpdateTime(LocalDateTime.now());

        userDetails = new org.springframework.security.core.userdetails.User(
                "admin", "encodedPassword", new ArrayList<>());
    }

    @Test
    @DisplayName("登录成功 - 成功场景")
    void testLoginSuccess() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtUtils.generateToken(userDetails)).thenReturn("test-jwt-token");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(userLevelMapper.selectById(1L)).thenReturn(testUserLevel);

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.getToken());
        assertEquals("admin", result.getUsername());
        assertEquals("管理员", result.getNickname());
        assertEquals("ADMIN", result.getRole());
        assertEquals(1L, result.getUserId());
        assertEquals(100, result.getPoints());
        assertEquals(1L, result.getLevelId());
        assertEquals("青铜会员", result.getLevelName());
        assertEquals("BRONZE", result.getLevelCode());

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userDetailsService, times(1)).loadUserByUsername("admin");
        verify(jwtUtils, times(1)).generateToken(userDetails);
        verify(userMapper, times(1)).selectOne(any(LambdaQueryWrapper.class));
        verify(userLevelMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("登录成功无等级 - 边界场景")
    void testLoginSuccessWithoutLevel() {
        testUser.setLevelId(null);
        testUser.setPoints(null);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtUtils.generateToken(userDetails)).thenReturn("test-jwt-token");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("test-jwt-token", result.getToken());
        assertEquals(0, result.getPoints());
        assertEquals("青铜会员", result.getLevelName());
        assertEquals("BRONZE", result.getLevelCode());

        verify(userLevelMapper, never()).selectById(anyLong());
    }

    @Test
    @DisplayName("登录成功等级不存在 - 边界场景")
    void testLoginSuccessWithLevelNotFound() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtUtils.generateToken(userDetails)).thenReturn("test-jwt-token");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(userLevelMapper.selectById(1L)).thenReturn(null);

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("青铜会员", result.getLevelName());
        assertEquals("BRONZE", result.getLevelCode());
    }

    @Test
    @DisplayName("登录失败密码错误 - 异常场景")
    void testLoginBadCredentials() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginDTO));

        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(jwtUtils, never()).generateToken(any());
        verify(userMapper, never()).selectOne(any());
    }

    @Test
    @DisplayName("登录失败用户不存在 - 异常场景")
    void testLoginUserNotFound() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("User not found"));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginDTO));
    }

    @Test
    @DisplayName("登录失败用户已禁用 - 异常场景")
    void testLoginUserDisabled() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new org.springframework.security.authentication.DisabledException("User disabled"));

        assertThrows(org.springframework.security.authentication.DisabledException.class,
                () -> authService.login(loginDTO));
    }

    @Test
    @DisplayName("登录失败认证异常 - 异常场景")
    void testLoginAuthenticationException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new RuntimeException("Authentication failed"));

        assertThrows(RuntimeException.class, () -> authService.login(loginDTO));
    }

    @Test
    @DisplayName("登录失败JWT生成异常 - 异常场景")
    void testLoginJwtGenerationException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtUtils.generateToken(userDetails)).thenThrow(new RuntimeException("JWT generation failed"));

        assertThrows(RuntimeException.class, () -> authService.login(loginDTO));

        verify(userMapper, never()).selectOne(any());
    }

    @Test
    @DisplayName("登录成功普通用户 - 边界场景")
    void testLoginSuccessWithRegularUser() {
        testUser.setRole("USER");
        testUser.setNickname("普通用户");
        testUser.setPoints(50);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(userDetails);
        when(jwtUtils.generateToken(userDetails)).thenReturn("test-jwt-token");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(testUser);
        when(userLevelMapper.selectById(1L)).thenReturn(testUserLevel);

        LoginVO result = authService.login(loginDTO);

        assertNotNull(result);
        assertEquals("USER", result.getRole());
        assertEquals("普通用户", result.getNickname());
        assertEquals(50, result.getPoints());
    }
}
