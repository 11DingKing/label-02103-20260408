package com.admin.repository;

import com.admin.entity.Product;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("商品仓库测试")
class ProductRepositoryTest {

    @Mock
    private JsonRepository jsonRepository;

    @InjectMocks
    private ProductRepository productRepository;

    private List<Product> testProducts;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId("prod001");
        testProduct.setName("测试商品");
        testProduct.setDescription("测试描述");
        testProduct.setPrice(new BigDecimal("99.99"));
        testProduct.setStock(100);
        testProduct.setCategory("电子产品");
        testProduct.setStatus("ON_SALE");
        testProduct.setCreatedAt(LocalDateTime.now());

        testProducts = new ArrayList<>();
        testProducts.add(testProduct);
    }

    @Test
    @DisplayName("查询所有商品")
    void findAll() {
        doReturn(testProducts).when(jsonRepository).readList(eq("products.json"), any());

        List<Product> result = productRepository.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("测试商品");
    }

    @Test
    @DisplayName("根据ID查询商品 - 存在")
    void findById_Exists() {
        doReturn(testProducts).when(jsonRepository).readList(eq("products.json"), any());

        Optional<Product> result = productRepository.findById("prod001");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("测试商品");
    }

    @Test
    @DisplayName("根据ID查询商品 - 不存在")
    void findById_NotExists() {
        doReturn(testProducts).when(jsonRepository).readList(eq("products.json"), any());

        Optional<Product> result = productRepository.findById("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("保存商品 - 新商品")
    void save_NewProduct() {
        doReturn(new ArrayList<Product>()).when(jsonRepository).readList(eq("products.json"), any());
        doNothing().when(jsonRepository).writeList(eq("products.json"), any());

        Product newProduct = new Product();
        newProduct.setId("prod002");
        newProduct.setName("新商品");

        productRepository.save(newProduct);

        verify(jsonRepository).writeList(eq("products.json"), any());
    }

    @Test
    @DisplayName("保存商品 - 更新现有商品")
    void save_UpdateProduct() {
        doReturn(new ArrayList<>(testProducts)).when(jsonRepository).readList(eq("products.json"), any());
        doNothing().when(jsonRepository).writeList(eq("products.json"), any());

        testProduct.setPrice(new BigDecimal("199.99"));
        productRepository.save(testProduct);

        verify(jsonRepository).writeList(eq("products.json"), any());
    }

    @Test
    @DisplayName("删除商品")
    void deleteById() {
        doReturn(new ArrayList<>(testProducts)).when(jsonRepository).readList(eq("products.json"), any());
        doNothing().when(jsonRepository).writeList(eq("products.json"), any());

        productRepository.deleteById("prod001");

        verify(jsonRepository).writeList(eq("products.json"), any());
    }

    @Test
    @DisplayName("检查商品名称是否存在 - 存在")
    void existsByName_Exists() {
        doReturn(testProducts).when(jsonRepository).readList(eq("products.json"), any());

        boolean exists = productRepository.existsByName("测试商品");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查商品名称是否存在 - 不存在")
    void existsByName_NotExists() {
        doReturn(testProducts).when(jsonRepository).readList(eq("products.json"), any());

        boolean exists = productRepository.existsByName("不存在的商品");

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("检查商品名称是否被其他商品占用 - 被占用")
    void existsByNameAndIdNot_Exists() {
        Product anotherProduct = new Product();
        anotherProduct.setId("prod002");
        anotherProduct.setName("测试商品");
        testProducts.add(anotherProduct);
        
        doReturn(testProducts).when(jsonRepository).readList(eq("products.json"), any());

        boolean exists = productRepository.existsByNameAndIdNot("测试商品", "prod002");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查商品名称是否被其他商品占用 - 未被占用")
    void existsByNameAndIdNot_NotExists() {
        doReturn(testProducts).when(jsonRepository).readList(eq("products.json"), any());

        boolean exists = productRepository.existsByNameAndIdNot("测试商品", "prod001");

        assertThat(exists).isFalse();
    }
}
