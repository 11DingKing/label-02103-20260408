package com.admin.service;

import com.admin.dto.PageResult;
import com.admin.dto.ProductDTO;
import com.admin.entity.Product;
import com.admin.exception.BusinessException;
import com.admin.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("商品服务测试")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product testProduct;
    private ProductDTO testProductDTO;
    private List<Product> productList;

    @BeforeEach
    void setUp() {
        testProduct = new Product();
        testProduct.setId("prod001");
        testProduct.setName("测试商品");
        testProduct.setDescription("这是一个测试商品");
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

        productList = new ArrayList<>();
        productList.add(testProduct);
    }

    @Test
    @DisplayName("获取商品列表 - 无过滤条件")
    void getProducts_NoFilter() {
        when(productRepository.findAll()).thenReturn(productList);

        PageResult<Product> result = productService.getProducts(null, null, 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
    }

    @Test
    @DisplayName("获取商品列表 - 关键字过滤")
    void getProducts_WithKeyword() {
        when(productRepository.findAll()).thenReturn(productList);

        PageResult<Product> result = productService.getProducts("测试", null, 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("获取商品列表 - 分类过滤")
    void getProducts_WithCategory() {
        when(productRepository.findAll()).thenReturn(productList);

        PageResult<Product> result = productService.getProducts(null, "电子产品", 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("获取商品列表 - 分类不匹配")
    void getProducts_CategoryNotMatch() {
        when(productRepository.findAll()).thenReturn(productList);

        PageResult<Product> result = productService.getProducts(null, "食品", 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(0);
    }

    @Test
    @DisplayName("获取商品列表 - 分页测试")
    void getProducts_Pagination() {
        List<Product> manyProducts = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            Product product = new Product();
            product.setId("prod" + i);
            product.setName("商品" + i);
            product.setCreatedAt(LocalDateTime.now().minusDays(i));
            manyProducts.add(product);
        }
        when(productRepository.findAll()).thenReturn(manyProducts);

        PageResult<Product> page1 = productService.getProducts(null, null, 1, 10);
        PageResult<Product> page2 = productService.getProducts(null, null, 2, 10);
        PageResult<Product> page3 = productService.getProducts(null, null, 3, 10);

        assertThat(page1.getList()).hasSize(10);
        assertThat(page2.getList()).hasSize(10);
        assertThat(page3.getList()).hasSize(5);
        assertThat(page1.getTotal()).isEqualTo(25);
    }

    @Test
    @DisplayName("根据ID获取商品 - 成功")
    void getProductById_Success() {
        when(productRepository.findById("prod001")).thenReturn(Optional.of(testProduct));

        Product product = productService.getProductById("prod001");

        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo("测试商品");
    }

    @Test
    @DisplayName("根据ID获取商品 - 商品不存在")
    void getProductById_NotFound() {
        when(productRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductById("nonexistent"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("商品不存在");
    }

    @Test
    @DisplayName("创建商品 - 成功")
    void createProduct_Success() {
        when(productRepository.existsByName("新商品")).thenReturn(false);
        doNothing().when(productRepository).save(any(Product.class));

        Product product = productService.createProduct(testProductDTO);

        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo("新商品");
        assertThat(product.getId()).isNotNull();
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("创建商品 - 商品名称已存在")
    void createProduct_NameExists() {
        when(productRepository.existsByName("新商品")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(testProductDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("商品名称已存在");
    }

    @Test
    @DisplayName("更新商品 - 成功")
    void updateProduct_Success() {
        when(productRepository.findById("prod001")).thenReturn(Optional.of(testProduct));
        when(productRepository.existsByNameAndIdNot("新商品", "prod001")).thenReturn(false);
        doNothing().when(productRepository).save(any(Product.class));

        Product product = productService.updateProduct("prod001", testProductDTO);

        assertThat(product).isNotNull();
        assertThat(product.getName()).isEqualTo("新商品");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("更新商品 - 商品不存在")
    void updateProduct_NotFound() {
        when(productRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateProduct("nonexistent", testProductDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("商品不存在");
    }

    @Test
    @DisplayName("更新商品 - 商品名称已被占用")
    void updateProduct_NameExists() {
        when(productRepository.findById("prod001")).thenReturn(Optional.of(testProduct));
        when(productRepository.existsByNameAndIdNot("新商品", "prod001")).thenReturn(true);

        assertThatThrownBy(() -> productService.updateProduct("prod001", testProductDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("商品名称已存在");
    }

    @Test
    @DisplayName("删除商品 - 成功")
    void deleteProduct_Success() {
        when(productRepository.findById("prod001")).thenReturn(Optional.of(testProduct));
        doNothing().when(productRepository).deleteById("prod001");

        productService.deleteProduct("prod001");

        verify(productRepository).deleteById("prod001");
    }

    @Test
    @DisplayName("删除商品 - 商品不存在")
    void deleteProduct_NotFound() {
        when(productRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.deleteProduct("nonexistent"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("商品不存在");
    }

    @Test
    @DisplayName("获取分类列表")
    void getCategories() {
        Product product2 = new Product();
        product2.setCategory("服装");
        Product product3 = new Product();
        product3.setCategory("电子产品");
        Product product4 = new Product();
        product4.setCategory(null);
        
        List<Product> products = List.of(testProduct, product2, product3, product4);
        when(productRepository.findAll()).thenReturn(products);

        List<String> categories = productService.getCategories();

        assertThat(categories).hasSize(2);
        assertThat(categories).containsExactly("服装", "电子产品");
    }
}
