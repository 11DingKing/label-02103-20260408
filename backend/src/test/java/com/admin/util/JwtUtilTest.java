package com.admin.util;

import com.admin.config.JwtConfig;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JWT工具类测试")
class JwtUtilTest {

    private JwtUtil jwtUtil;
    private JwtConfig jwtConfig;

    @BeforeEach
    void setUp() {
        jwtConfig = new JwtConfig();
        jwtConfig.setSecret("admin-system-jwt-secret-key-for-testing-purpose-only-32chars");
        jwtConfig.setExpiration(3600000L); // 1 hour
        jwtUtil = new JwtUtil(jwtConfig);
    }

    @Test
    @DisplayName("生成Token成功")
    void generateToken_Success() {
        String token = jwtUtil.generateToken("testuser", "USER");

        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts
    }

    @Test
    @DisplayName("解析Token成功")
    void parseToken_Success() {
        String token = jwtUtil.generateToken("testuser", "ADMIN");

        Claims claims = jwtUtil.parseToken(token);

        assertThat(claims).isNotNull();
        assertThat(claims.getSubject()).isEqualTo("testuser");
        assertThat(claims.get("role")).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("验证Token - 有效Token")
    void validateToken_Valid() {
        String token = jwtUtil.generateToken("testuser", "USER");

        boolean isValid = jwtUtil.validateToken(token);

        assertThat(isValid).isTrue();
    }

    @Test
    @DisplayName("验证Token - 无效Token")
    void validateToken_Invalid() {
        boolean isValid = jwtUtil.validateToken("invalid.token.here");

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("验证Token - 空Token")
    void validateToken_Empty() {
        boolean isValid = jwtUtil.validateToken("");

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("验证Token - null Token")
    void validateToken_Null() {
        boolean isValid = jwtUtil.validateToken(null);

        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("从Token获取用户名")
    void getUsernameFromToken_Success() {
        String token = jwtUtil.generateToken("admin", "ADMIN");

        String username = jwtUtil.getUsernameFromToken(token);

        assertThat(username).isEqualTo("admin");
    }

    @Test
    @DisplayName("Token过期测试")
    void token_Expiration() throws InterruptedException {
        // 设置很短的过期时间
        jwtConfig.setExpiration(100L); // 100ms
        JwtUtil shortLivedJwtUtil = new JwtUtil(jwtConfig);
        
        String token = shortLivedJwtUtil.generateToken("testuser", "USER");
        
        // 等待Token过期
        Thread.sleep(200);
        
        boolean isValid = shortLivedJwtUtil.validateToken(token);
        
        assertThat(isValid).isFalse();
    }

    @Test
    @DisplayName("不同用户生成不同Token")
    void differentUsers_DifferentTokens() {
        String token1 = jwtUtil.generateToken("user1", "USER");
        String token2 = jwtUtil.generateToken("user2", "USER");

        assertThat(token1).isNotEqualTo(token2);
    }

    @Test
    @DisplayName("相同用户多次生成Token不同")
    void sameUser_DifferentTokens() throws InterruptedException {
        String token1 = jwtUtil.generateToken("testuser", "USER");
        Thread.sleep(10); // 确保时间戳不同
        String token2 = jwtUtil.generateToken("testuser", "USER");

        assertThat(token1).isNotEqualTo(token2);
    }
}
