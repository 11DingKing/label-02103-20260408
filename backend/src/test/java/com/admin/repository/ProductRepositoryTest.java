package com.admin.repository;

import com.admin.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DisplayName("商品仓库测试")
class ProductRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productRepository;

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
        testProduct.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("查询所有商品")
    void findAll() {
        entityManager.persist(testProduct);
        entityManager.flush();

        List<Product> result = productRepository.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("测试商品");
    }

    @Test
    @DisplayName("根据ID查询商品 - 存在")
    void findById_Exists() {
        entityManager.persist(testProduct);
        entityManager.flush();

        Optional<Product> result = productRepository.findById("prod001");

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("测试商品");
    }

    @Test
    @DisplayName("根据ID查询商品 - 不存在")
    void findById_NotExists() {
        Optional<Product> result = productRepository.findById("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("保存商品 - 新商品")
    void save_NewProduct() {
        Product newProduct = new Product();
        newProduct.setId("prod002");
        newProduct.setName("新商品");
        newProduct.setPrice(new BigDecimal("199.99"));
        newProduct.setCreatedAt(LocalDateTime.now());
        newProduct.setUpdatedAt(LocalDateTime.now());

        Product saved = productRepository.save(newProduct);

        assertThat(saved.getId()).isEqualTo("prod002");
        assertThat(saved.getName()).isEqualTo("新商品");
    }

    @Test
    @DisplayName("保存商品 - 更新现有商品")
    void save_UpdateProduct() {
        entityManager.persist(testProduct);
        entityManager.flush();

        testProduct.setPrice(new BigDecimal("199.99"));
        Product updated = productRepository.save(testProduct);

        assertThat(updated.getPrice()).isEqualTo(new BigDecimal("199.99"));
    }

    @Test
    @DisplayName("删除商品")
    void deleteById() {
        entityManager.persist(testProduct);
        entityManager.flush();

        productRepository.deleteById("prod001");

        Optional<Product> result = productRepository.findById("prod001");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("检查商品名称是否存在 - 存在")
    void existsByName_Exists() {
        entityManager.persist(testProduct);
        entityManager.flush();

        boolean exists = productRepository.existsByName("测试商品");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查商品名称是否存在 - 不存在")
    void existsByName_NotExists() {
        boolean exists = productRepository.existsByName("不存在的商品");

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("检查商品名称是否被其他商品占用 - 被占用")
    void existsByNameAndIdNot_Exists() {
        Product anotherProduct = new Product();
        anotherProduct.setId("prod002");
        anotherProduct.setName("另一个商品");
        anotherProduct.setPrice(new BigDecimal("299.99"));
        anotherProduct.setCreatedAt(LocalDateTime.now());
        anotherProduct.setUpdatedAt(LocalDateTime.now());
        
        entityManager.persist(testProduct);
        entityManager.persist(anotherProduct);
        entityManager.flush();

        boolean exists = productRepository.existsByNameAndIdNot("测试商品", "prod002");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查商品名称是否被其他商品占用 - 未被占用")
    void existsByNameAndIdNot_NotExists() {
        entityManager.persist(testProduct);
        entityManager.flush();

        boolean exists = productRepository.existsByNameAndIdNot("测试商品", "prod001");

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("按分类统计商品数量")
    void countByCategory() {
        Product product2 = new Product();
        product2.setId("prod002");
        product2.setName("商品2");
        product2.setCategory("电子产品");
        product2.setPrice(new BigDecimal("199.99"));
        product2.setCreatedAt(LocalDateTime.now());
        product2.setUpdatedAt(LocalDateTime.now());

        Product product3 = new Product();
        product3.setId("prod003");
        product3.setName("商品3");
        product3.setCategory("服装");
        product3.setPrice(new BigDecimal("99.99"));
        product3.setCreatedAt(LocalDateTime.now());
        product3.setUpdatedAt(LocalDateTime.now());

        entityManager.persist(testProduct);
        entityManager.persist(product2);
        entityManager.persist(product3);
        entityManager.flush();

        long count = productRepository.countByCategory("电子产品");

        assertThat(count).isEqualTo(2);
    }
}
