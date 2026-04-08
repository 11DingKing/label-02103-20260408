package com.admin.config;

import com.admin.entity.Category;
import com.admin.entity.Product;
import com.admin.entity.User;
import com.admin.repository.CategoryRepository;
import com.admin.repository.ProductRepository;
import com.admin.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("数据库为空，开始初始化数据...");
            initializeData();
        } else {
            log.info("数据库已有数据，跳过初始化");
        }
    }

    private void initializeData() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        try {
            initializeUsers(objectMapper);
            initializeProducts(objectMapper);
            initializeCategories(objectMapper);
            log.info("数据初始化完成");
        } catch (Exception e) {
            log.error("数据初始化失败", e);
        }
    }

    private void initializeUsers(ObjectMapper objectMapper) {
        try {
            ClassPathResource resource = new ClassPathResource("data/users.json");
            if (resource.exists()) {
                try (InputStream is = resource.getInputStream()) {
                    List<User> users = objectMapper.readValue(is, new TypeReference<List<User>>() {});
                    if (!users.isEmpty()) {
                        userRepository.saveAll(users);
                        log.info("初始化用户数据: {} 条", users.size());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("读取用户数据文件失败: {}", e.getMessage());
        }
    }

    private void initializeProducts(ObjectMapper objectMapper) {
        try {
            ClassPathResource resource = new ClassPathResource("data/products.json");
            if (resource.exists()) {
                try (InputStream is = resource.getInputStream()) {
                    List<Product> products = objectMapper.readValue(is, new TypeReference<List<Product>>() {});
                    if (!products.isEmpty()) {
                        productRepository.saveAll(products);
                        log.info("初始化商品数据: {} 条", products.size());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("读取商品数据文件失败: {}", e.getMessage());
        }
    }

    private void initializeCategories(ObjectMapper objectMapper) {
        try {
            ClassPathResource resource = new ClassPathResource("data/categories.json");
            if (resource.exists()) {
                try (InputStream is = resource.getInputStream()) {
                    List<Category> categories = objectMapper.readValue(is, new TypeReference<List<Category>>() {});
                    if (!categories.isEmpty()) {
                        categoryRepository.saveAll(categories);
                        log.info("初始化分类数据: {} 条", categories.size());
                    }
                }
            }
        } catch (Exception e) {
            log.warn("读取分类数据文件失败: {}", e.getMessage());
        }
    }
}
