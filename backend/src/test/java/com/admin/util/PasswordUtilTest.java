package com.admin.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("密码工具类测试")
class PasswordUtilTest {

    private PasswordUtil passwordUtil;

    @BeforeEach
    void setUp() {
        passwordUtil = new PasswordUtil();
    }

    @Test
    @DisplayName("密码加密 - 生成BCrypt哈希")
    void encode_Success() {
        String rawPassword = "password123";
        
        String encoded = passwordUtil.encode(rawPassword);
        
        assertThat(encoded).isNotNull();
        assertThat(encoded).startsWith("$2a$");
        assertThat(encoded).hasSize(60);
    }

    @Test
    @DisplayName("密码加密 - 相同密码生成不同哈希")
    void encode_DifferentHashForSamePassword() {
        String rawPassword = "password123";
        
        String encoded1 = passwordUtil.encode(rawPassword);
        String encoded2 = passwordUtil.encode(rawPassword);
        
        assertThat(encoded1).isNotEqualTo(encoded2);
    }

    @Test
    @DisplayName("密码验证 - 正确密码匹配")
    void matches_CorrectPassword() {
        String rawPassword = "password123";
        String encoded = passwordUtil.encode(rawPassword);
        
        boolean matches = passwordUtil.matches(rawPassword, encoded);
        
        assertThat(matches).isTrue();
    }

    @Test
    @DisplayName("密码验证 - 错误密码不匹配")
    void matches_WrongPassword() {
        String rawPassword = "password123";
        String encoded = passwordUtil.encode(rawPassword);
        
        boolean matches = passwordUtil.matches("wrongpassword", encoded);
        
        assertThat(matches).isFalse();
    }

    @Test
    @DisplayName("密码验证 - 兼容明文密码（过渡期）")
    void matches_PlaintextPassword() {
        String rawPassword = "password123";
        String plaintextStored = "password123";
        
        boolean matches = passwordUtil.matches(rawPassword, plaintextStored);
        
        assertThat(matches).isTrue();
    }

    @Test
    @DisplayName("密码验证 - 明文密码不匹配")
    void matches_PlaintextPasswordWrong() {
        String rawPassword = "password123";
        String plaintextStored = "differentpassword";
        
        boolean matches = passwordUtil.matches(rawPassword, plaintextStored);
        
        assertThat(matches).isFalse();
    }

    @Test
    @DisplayName("判断密码是否已加密 - BCrypt格式")
    void isEncoded_BcryptFormat() {
        String encoded = passwordUtil.encode("password123");
        
        boolean isEncoded = passwordUtil.isEncoded(encoded);
        
        assertThat(isEncoded).isTrue();
    }

    @Test
    @DisplayName("判断密码是否已加密 - 明文格式")
    void isEncoded_PlaintextFormat() {
        String plaintext = "password123";
        
        boolean isEncoded = passwordUtil.isEncoded(plaintext);
        
        assertThat(isEncoded).isFalse();
    }

    @Test
    @DisplayName("判断密码是否已加密 - null值")
    void isEncoded_NullValue() {
        boolean isEncoded = passwordUtil.isEncoded(null);
        
        assertThat(isEncoded).isFalse();
    }

    @Test
    @DisplayName("密码加密 - 空字符串")
    void encode_EmptyString() {
        String encoded = passwordUtil.encode("");
        
        assertThat(encoded).isNotNull();
        assertThat(encoded).startsWith("$2a$");
    }

    @Test
    @DisplayName("密码加密 - 特殊字符")
    void encode_SpecialCharacters() {
        String rawPassword = "P@ssw0rd!#$%^&*()";
        String encoded = passwordUtil.encode(rawPassword);
        
        assertThat(encoded).isNotNull();
        assertThat(passwordUtil.matches(rawPassword, encoded)).isTrue();
    }

    @Test
    @DisplayName("密码加密 - 中文密码")
    void encode_ChinesePassword() {
        String rawPassword = "密码测试123";
        String encoded = passwordUtil.encode(rawPassword);
        
        assertThat(encoded).isNotNull();
        assertThat(passwordUtil.matches(rawPassword, encoded)).isTrue();
    }

    @Test
    @DisplayName("密码加密 - 长密码")
    void encode_LongPassword() {
        String rawPassword = "a".repeat(100);
        String encoded = passwordUtil.encode(rawPassword);
        
        assertThat(encoded).isNotNull();
        assertThat(passwordUtil.matches(rawPassword, encoded)).isTrue();
    }
}
