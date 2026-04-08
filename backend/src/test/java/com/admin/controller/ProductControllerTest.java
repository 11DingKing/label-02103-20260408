package com.admin.controller;

import com.admin.dto.PageResult;
import com.admin.dto.ProductDTO;
import com.admin.entity.Product;
import com.admin.exception.BusinessException;
import com.admin.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.annotation.Import;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import({com.admin.exception.GlobalExceptionHandler.class})
@DisplayName("商品控制器测试")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    private Product testProduct;
    private ProductDTO testProductDTO;
    private PageResult<Product> pageResult;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId("prod001");
        testProduct.setName("测试商品");
        testProduct.setDescription("测试商品描述");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setStock(100);
        testProduct.setCategory("电子产品");
        testProduct.setStatus("ON_SALE");
        testProduct.setCreatedAt(LocalDateTime.now());
        testProduct.setUpdatedAt(LocalDateTime.now());

        testProductDTO = new ProductDTO();
        testProductDTO.setName("新商品");
        testProductDTO.setDescription("新商品描述");
        testProductDTO.setPrice(new BigDecimal("199.99"));
        testProductDTO.setStock(50);
        testProductDTO.setCategory("服装");
        testProductDTO.setStatus("ON_SALE");

        pageResult = PageResult.of(List.of(testProduct), 1L, 1, 10);
    }

    @Test
    @DisplayName("获取商品列表")
    void getProducts_Success() throws Exception {
        when(productService.getProducts(any(), any(), anyInt(), anyInt())).thenReturn(pageResult);

        mockMvc.perform(get("/api/products")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].name").value("测试商品"));
    }

    @Test
    @DisplayName("获取商品列表 - 带关键字和分类")
    void getProducts_WithFilters() throws Exception {
        when(productService.getProducts(eq("测试"), eq("电子产品"), anyInt(), anyInt()))
                .thenReturn(pageResult);

        mockMvc.perform(get("/api/products")
                        .param("keyword", "测试")
                        .param("category", "电子产品")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("根据ID获取商品")
    void getProductById_Success() throws Exception {
        when(productService.getProductById("prod001")).thenReturn(testProduct);

        mockMvc.perform(get("/api/products/prod001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("测试商品"));
    }

    @Test
    @DisplayName("根据ID获取商品 - 商品不存在")
    void getProductById_NotFound() throws Exception {
        when(productService.getProductById("nonexistent"))
                .thenThrow(new BusinessException("商品不存在"));

        mockMvc.perform(get("/api/products/nonexistent"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    @Test
    @DisplayName("创建商品成功")
    void createProduct_Success() throws Exception {
        when(productService.createProduct(any(ProductDTO.class))).thenReturn(testProduct);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("创建商品 - 名称为空")
    void createProduct_NameEmpty() throws Exception {
        testProductDTO.setName("");

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("创建商品 - 价格为空")
    void createProduct_PriceNull() throws Exception {
        testProductDTO.setPrice(null);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("创建商品 - 价格小于等于0")
    void createProduct_PriceInvalid() throws Exception {
        testProductDTO.setPrice(new BigDecimal("0"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("创建商品 - 库存为负数")
    void createProduct_StockNegative() throws Exception {
        testProductDTO.setStock(-1);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("创建商品 - 商品名称已存在")
    void createProduct_NameExists() throws Exception {
        when(productService.createProduct(any(ProductDTO.class)))
                .thenThrow(new BusinessException("商品名称已存在"));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("商品名称已存在"));
    }

    @Test
    @DisplayName("更新商品成功")
    void updateProduct_Success() throws Exception {
        when(productService.updateProduct(eq("prod001"), any(ProductDTO.class)))
                .thenReturn(testProduct);

        mockMvc.perform(put("/api/products/prod001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("更新商品 - 商品不存在")
    void updateProduct_NotFound() throws Exception {
        when(productService.updateProduct(eq("nonexistent"), any(ProductDTO.class)))
                .thenThrow(new BusinessException("商品不存在"));

        mockMvc.perform(put("/api/products/nonexistent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProductDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    @Test
    @DisplayName("删除商品成功")
    void deleteProduct_Success() throws Exception {
        doNothing().when(productService).deleteProduct("prod001");

        mockMvc.perform(delete("/api/products/prod001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("删除商品 - 商品不存在")
    void deleteProduct_NotFound() throws Exception {
        doThrow(new BusinessException("商品不存在")).when(productService).deleteProduct("nonexistent");

        mockMvc.perform(delete("/api/products/nonexistent"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    @Test
    @DisplayName("获取分类列表")
    void getCategories_Success() throws Exception {
        when(productService.getCategories()).thenReturn(List.of("电子产品", "服装", "食品"));

        mockMvc.perform(get("/api/products/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0]").value("电子产品"));
    }
}
