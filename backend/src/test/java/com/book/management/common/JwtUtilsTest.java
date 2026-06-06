package com.book.management.common;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JWT工具类测试")
class JwtUtilsTest {

    private JwtUtils jwtUtils;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "secret", "book_secret_key_2026_antigravity_test_secret_key_for_jwt_token_generation");
        ReflectionTestUtils.setField(jwtUtils, "expiration", 604800L);
        userDetails = new User("testuser", "password", new ArrayList<>());
    }

    @Test
    @DisplayName("生成Token - 成功场景")
    void testGenerateToken() {
        String token = jwtUtils.generateToken(userDetails);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    @DisplayName("验证Token - 成功场景")
    void testValidateToken() {
        String token = jwtUtils.generateToken(userDetails);
        Boolean isValid = jwtUtils.validateToken(token, userDetails);
        assertTrue(isValid);
    }

    @Test
    @DisplayName("提取用户名 - 成功场景")
    void testExtractUsername() {
        String token = jwtUtils.generateToken(userDetails);
        String username = jwtUtils.extractUsername(token);
        assertEquals("testuser", username);
    }

    @Test
    @DisplayName("提取过期时间 - 成功场景")
    void testExtractExpiration() {
        String token = jwtUtils.generateToken(userDetails);
        Date expiration = jwtUtils.extractExpiration(token);
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    @DisplayName("Token未过期 - 成功场景")
    void testTokenNotExpired() {
        String token = jwtUtils.generateToken(userDetails);
        Date expiration = jwtUtils.extractExpiration(token);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    @DisplayName("验证不同用户Token失败 - 异常场景")
    void testValidateTokenWithDifferentUser() {
        String token = jwtUtils.generateToken(userDetails);
        UserDetails differentUser = new User("otheruser", "password", new ArrayList<>());
        Boolean isValid = jwtUtils.validateToken(token, differentUser);
        assertFalse(isValid);
    }

    @Test
    @DisplayName("提取用户名正确处理 - 边界场景")
    void testExtractClaim() {
        String token = jwtUtils.generateToken(userDetails);
        String subject = jwtUtils.extractClaim(token, claims -> claims.getSubject());
        assertEquals("testuser", subject);
    }

    @Test
    @DisplayName("Token生成唯一性 - 边界场景")
    void testTokenUnique() throws InterruptedException {
        String token1 = jwtUtils.generateToken(userDetails);
        Thread.sleep(1000);
        String token2 = jwtUtils.generateToken(userDetails);
        assertNotEquals(token1, token2);
    }

    @Test
    @DisplayName("验证null Token - 异常场景")
    void testValidateNullToken() {
        assertThrows(Exception.class, () -> jwtUtils.validateToken(null, userDetails));
    }

    @Test
    @DisplayName("验证空Token - 异常场景")
    void testValidateEmptyToken() {
        assertThrows(Exception.class, () -> jwtUtils.validateToken("", userDetails));
    }

    @Test
    @DisplayName("验证无效Token - 异常场景")
    void testValidateInvalidToken() {
        assertThrows(Exception.class, () -> jwtUtils.validateToken("invalid.token.here", userDetails));
    }
}
