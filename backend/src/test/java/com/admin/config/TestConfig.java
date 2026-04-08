package com.admin.config;

import com.admin.exception.GlobalExceptionHandler;
import com.admin.interceptor.AuthInterceptor;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;

@TestConfiguration
@Import(GlobalExceptionHandler.class)
public class TestConfig {

    @Bean
    @Primary
    public JwtConfig testJwtConfig() {
        JwtConfig config = new JwtConfig();
        config.setSecret("admin-system-jwt-secret-key-for-testing-purpose-only-32chars");
        config.setExpiration(3600000L);
        return config;
    }
}
