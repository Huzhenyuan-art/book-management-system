package com.book.management.controller;

import com.book.management.common.GlobalExceptionHandler;
import com.book.management.dto.LoginDTO;
import com.book.management.service.AuthService;
import com.book.management.vo.LoginVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("认证控制器单元测试")
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private LoginDTO loginDTO;
    private LoginVO loginVO;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("123456");

        loginVO = LoginVO.builder()
                .token("test-jwt-token")
                .username("admin")
                .nickname("管理员")
                .role("ADMIN")
                .userId(1L)
                .points(100)
                .levelId(1L)
                .levelName("青铜会员")
                .levelCode("BRONZE")
                .build();
    }

    @Test
    @DisplayName("登录成功 - 成功场景")
    void testLoginSuccess() throws Exception {
        when(authService.login(any(LoginDTO.class))).thenReturn(loginVO);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data.token").value("test-jwt-token"))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.nickname").value("管理员"))
                .andExpect(jsonPath("$.data.role").value("ADMIN"))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andExpect(jsonPath("$.data.points").value(100))
                .andExpect(jsonPath("$.data.levelId").value(1))
                .andExpect(jsonPath("$.data.levelName").value("青铜会员"))
                .andExpect(jsonPath("$.data.levelCode").value("BRONZE"));

        verify(authService, times(1)).login(any(LoginDTO.class));
    }

    @Test
    @DisplayName("登录成功普通用户 - 边界场景")
    void testLoginSuccessRegularUser() throws Exception {
        LoginVO regularUserVO = LoginVO.builder()
                .token("test-jwt-token-user")
                .username("user")
                .nickname("普通用户")
                .role("USER")
                .userId(2L)
                .points(50)
                .levelName("青铜会员")
                .levelCode("BRONZE")
                .build();

        loginDTO.setUsername("user");
        when(authService.login(any(LoginDTO.class))).thenReturn(regularUserVO);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.role").value("USER"))
                .andExpect(jsonPath("$.data.nickname").value("普通用户"))
                .andExpect(jsonPath("$.data.points").value(50));

        verify(authService, times(1)).login(any(LoginDTO.class));
    }

    @Test
    @DisplayName("登录失败密码错误 - 异常场景")
    void testLoginBadCredentials() throws Exception {
        when(authService.login(any(LoginDTO.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("Bad credentials"));

        verify(authService, times(1)).login(any(LoginDTO.class));
    }

    @Test
    @DisplayName("登录失败用户不存在 - 异常场景")
    void testLoginUserNotFound() throws Exception {
        when(authService.login(any(LoginDTO.class)))
                .thenThrow(new BadCredentialsException("User not found"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    @DisplayName("登录失败用户已禁用 - 异常场景")
    void testLoginUserDisabled() throws Exception {
        when(authService.login(any(LoginDTO.class)))
                .thenThrow(new org.springframework.security.authentication.DisabledException("User disabled"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("User disabled"));
    }

    @Test
    @DisplayName("登录失败运行时异常 - 异常场景")
    void testLoginRuntimeException() throws Exception {
        when(authService.login(any(LoginDTO.class)))
                .thenThrow(new RuntimeException("系统错误"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("系统错误"));
    }

    @Test
    @DisplayName("登录参数校验失败用户名为空 - 边界场景")
    void testLoginValidationEmptyUsername() throws Exception {
        loginDTO.setUsername("");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("登录参数校验失败密码为空 - 边界场景")
    void testLoginValidationEmptyPassword() throws Exception {
        loginDTO.setPassword("");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("登录参数校验失败用户名为null - 边界场景")
    void testLoginValidationNullUsername() throws Exception {
        loginDTO.setUsername(null);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("登录参数校验失败密码为null - 边界场景")
    void testLoginValidationNullPassword() throws Exception {
        loginDTO.setPassword(null);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("登录请求体为空 - 边界场景")
    void testLoginWithEmptyBody() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("登录请求体格式错误 - 异常场景")
    void testLoginWithInvalidJson() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("登录无等级信息 - 边界场景")
    void testLoginWithoutLevel() throws Exception {
        LoginVO voWithoutLevel = LoginVO.builder()
                .token("test-jwt-token")
                .username("admin")
                .nickname("管理员")
                .role("ADMIN")
                .userId(1L)
                .points(0)
                .levelName("青铜会员")
                .levelCode("BRONZE")
                .build();

        when(authService.login(any(LoginDTO.class))).thenReturn(voWithoutLevel);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.levelName").value("青铜会员"))
                .andExpect(jsonPath("$.data.levelCode").value("BRONZE"))
                .andExpect(jsonPath("$.data.points").value(0));
    }
}
