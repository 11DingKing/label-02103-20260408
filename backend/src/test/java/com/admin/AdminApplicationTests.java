package com.admin;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("应用启动测试")
class AdminApplicationTests {

    @Test
    @DisplayName("应用上下文加载成功")
    void contextLoads() {
        // 验证Spring上下文能够正常加载
    }
}
