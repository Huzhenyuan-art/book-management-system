package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.common.JwtUtils;
import com.book.management.dto.LoginDTO;
import com.book.management.entity.User;
import com.book.management.entity.UserLevel;
import com.book.management.mapper.UserLevelMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.AuthService;
import com.book.management.vo.LoginVO;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;
    private final UserMapper userMapper;
    private final UserLevelMapper userLevelMapper;

    public AuthServiceImpl(AuthenticationManager authenticationManager,
                          JwtUtils jwtUtils,
                          UserDetailsService userDetailsService,
                          UserMapper userMapper,
                          UserLevelMapper userLevelMapper) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
        this.userMapper = userMapper;
        this.userLevelMapper = userLevelMapper;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getUsername(),
                        loginDTO.getPassword()));

        UserDetails userDetails = userDetailsService.loadUserByUsername(loginDTO.getUsername());
        String jwt = jwtUtils.generateToken(userDetails);

        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, loginDTO.getUsername()));

        UserLevel level = null;
        if (user.getLevelId() != null) {
            level = userLevelMapper.selectById(user.getLevelId());
        }

        return buildLoginVO(jwt, user, level);
    }

    private LoginVO buildLoginVO(String jwt, User user, UserLevel level) {
        return LoginVO.builder()
                .token(jwt)
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(user.getRole())
                .userId(user.getId())
                .points(user.getPoints() != null ? user.getPoints() : 0)
                .levelId(user.getLevelId())
                .levelName(level != null ? level.getLevelName() : "青铜会员")
                .levelCode(level != null ? level.getLevelCode() : "BRONZE")
                .build();
    }
}
