package com.admin.integration;

import com.admin.dto.ProductDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("商品管理集成测试")
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String createdProductId;

    @Test
    @Order(1)
    @DisplayName("集成测试 - 创建商品")
    void createProduct_Integration() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("集成测试商品");
        productDTO.setDescription("这是集成测试创建的商品");
        productDTO.setPrice(new BigDecimal("299.99"));
        productDTO.setStock(100);
        productDTO.setCategory("测试分类");
        productDTO.setStatus("ON_SALE");

        MvcResult result = mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("集成测试商品"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        createdProductId = objectMapper.readTree(response).path("data").path("id").asText();
        assertThat(createdProductId).isNotEmpty();
    }

    @Test
    @Order(2)
    @DisplayName("集成测试 - 获取商品列表")
    void getProducts_Integration() throws Exception {
        mockMvc.perform(get("/api/products")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list").isArray());
    }

    @Test
    @Order(3)
    @DisplayName("集成测试 - 根据ID获取商品")
    void getProductById_Integration() throws Exception {
        if (createdProductId == null) {
            createProduct_Integration();
        }

        mockMvc.perform(get("/api/products/" + createdProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("集成测试商品"));
    }

    @Test
    @Order(4)
    @DisplayName("集成测试 - 按分类筛选商品")
    void getProductsByCategory_Integration() throws Exception {
        mockMvc.perform(get("/api/products")
                        .param("category", "测试分类")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(5)
    @DisplayName("集成测试 - 搜索商品")
    void searchProducts_Integration() throws Exception {
        mockMvc.perform(get("/api/products")
                        .param("keyword", "集成测试")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    @DisplayName("集成测试 - 更新商品")
    void updateProduct_Integration() throws Exception {
        if (createdProductId == null) {
            createProduct_Integration();
        }

        ProductDTO updateDTO = new ProductDTO();
        updateDTO.setName("更新后的商品");
        updateDTO.setDescription("更新后的描述");
        updateDTO.setPrice(new BigDecimal("399.99"));
        updateDTO.setStock(200);
        updateDTO.setCategory("更新分类");
        updateDTO.setStatus("ON_SALE");

        mockMvc.perform(put("/api/products/" + createdProductId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("更新后的商品"))
                .andExpect(jsonPath("$.data.price").value(399.99));
    }

    @Test
    @Order(7)
    @DisplayName("集成测试 - 获取分类列表")
    void getCategories_Integration() throws Exception {
        mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @Order(8)
    @DisplayName("集成测试 - 删除商品")
    void deleteProduct_Integration() throws Exception {
        if (createdProductId == null) {
            createProduct_Integration();
        }

        mockMvc.perform(delete("/api/products/" + createdProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));

        // 验证商品已被删除
        mockMvc.perform(get("/api/products/" + createdProductId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    @Test
    @Order(9)
    @DisplayName("集成测试 - 创建重复商品名称")
    void createDuplicateProduct_Integration() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("重复测试商品");
        productDTO.setPrice(new BigDecimal("99.99"));
        productDTO.setStock(50);

        // 创建第一个商品
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isOk());

        // 尝试创建相同名称的商品
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("商品名称已存在"));
    }

    @Test
    @Order(10)
    @DisplayName("集成测试 - 验证价格边界")
    void createProduct_PriceBoundary() throws Exception {
        ProductDTO productDTO = new ProductDTO();
        productDTO.setName("边界测试商品");
        productDTO.setPrice(new BigDecimal("0.01")); // 最小有效价格
        productDTO.setStock(0); // 最小有效库存

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
