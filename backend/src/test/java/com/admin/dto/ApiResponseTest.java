package com.admin.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("API响应DTO测试")
class ApiResponseTest {

    @Test
    @DisplayName("创建成功响应 - 只有数据")
    void success_WithData() {
        String data = "test data";
        
        ApiResponse<String> response = ApiResponse.success(data);
        
        assertThat(response.getCode()).isEqualTo(200);
        assertThat(response.getMessage()).isEqualTo("操作成功");
        assertThat(response.getData()).isEqualTo("test data");
    }

    @Test
    @DisplayName("创建成功响应 - 带消息和数据")
    void success_WithMessageAndData() {
        String data = "test data";
        
        ApiResponse<String> response = ApiResponse.success("自定义消息", data);
        
        assertThat(response.getCode()).isEqualTo(200);
        assertThat(response.getMessage()).isEqualTo("自定义消息");
        assertThat(response.getData()).isEqualTo("test data");
    }

    @Test
    @DisplayName("创建错误响应 - 带状态码和消息")
    void error_WithCodeAndMessage() {
        ApiResponse<Void> response = ApiResponse.error(404, "资源不存在");
        
        assertThat(response.getCode()).isEqualTo(404);
        assertThat(response.getMessage()).isEqualTo("资源不存在");
        assertThat(response.getData()).isNull();
    }

    @Test
    @DisplayName("创建错误响应 - 只有消息")
    void error_WithMessage() {
        ApiResponse<Void> response = ApiResponse.error("操作失败");
        
        assertThat(response.getCode()).isEqualTo(500);
        assertThat(response.getMessage()).isEqualTo("操作失败");
        assertThat(response.getData()).isNull();
    }
}
