package com.admin.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("分页结果DTO测试")
class PageResultTest {

    @Test
    @DisplayName("创建分页结果")
    void of_Success() {
        List<String> list = Arrays.asList("item1", "item2", "item3");
        
        PageResult<String> result = PageResult.of(list, 100L, 1, 10);
        
        assertThat(result.getList()).hasSize(3);
        assertThat(result.getTotal()).isEqualTo(100L);
        assertThat(result.getPage()).isEqualTo(1);
        assertThat(result.getPageSize()).isEqualTo(10);
    }

    @Test
    @DisplayName("创建空分页结果")
    void of_EmptyList() {
        List<String> list = List.of();
        
        PageResult<String> result = PageResult.of(list, 0L, 1, 10);
        
        assertThat(result.getList()).isEmpty();
        assertThat(result.getTotal()).isEqualTo(0L);
    }
}
