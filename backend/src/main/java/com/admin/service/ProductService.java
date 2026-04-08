package com.admin.service;

import com.admin.dto.PageResult;
import com.admin.dto.ProductDTO;
import com.admin.entity.Product;
import com.admin.exception.BusinessException;
import com.admin.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public PageResult<Product> getProducts(String keyword, String category, int page, int pageSize) {
        List<Product> allProducts = productRepository.findAll();
        
        // 过滤
        if (StringUtils.hasText(keyword)) {
            allProducts = allProducts.stream()
                    .filter(p -> p.getName().contains(keyword) 
                            || (p.getDescription() != null && p.getDescription().contains(keyword)))
                    .collect(Collectors.toList());
        }
        
        if (StringUtils.hasText(category)) {
            allProducts = allProducts.stream()
                    .filter(p -> category.equals(p.getCategory()))
                    .collect(Collectors.toList());
        }
        
        // 排序
        allProducts.sort(Comparator.comparing(Product::getCreatedAt).reversed());
        
        // 分页
        long total = allProducts.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, allProducts.size());
        
        List<Product> pageData = start < allProducts.size() 
                ? allProducts.subList(start, end) 
                : List.of();
        
        return PageResult.of(pageData, total, page, pageSize);
    }

    public Product getProductById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
    }

    public Product createProduct(ProductDTO dto) {
        if (productRepository.existsByName(dto.getName())) {
            throw new BusinessException("商品名称已存在");
        }

        Product product = new Product();
        BeanUtils.copyProperties(dto, product);
        product.setId(UUID.randomUUID().toString().replace("-", "").substring(0, 8));
        product.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : "ON_SALE");
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());

        productRepository.save(product);
        log.info("创建商品成功: {}", product.getName());
        
        return product;
    }

    public Product updateProduct(String id, ProductDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));

        if (productRepository.existsByNameAndIdNot(dto.getName(), id)) {
            throw new BusinessException("商品名称已存在");
        }

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(dto.getCategory());
        if (StringUtils.hasText(dto.getStatus())) {
            product.setStatus(dto.getStatus());
        }
        product.setImageUrl(dto.getImageUrl());
        product.setUpdatedAt(LocalDateTime.now());

        productRepository.save(product);
        log.info("更新商品成功: {}", product.getName());
        
        return product;
    }

    public void deleteProduct(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("商品不存在"));
        
        productRepository.deleteById(id);
        log.info("删除商品成功: {}", product.getName());
    }

    public List<String> getCategories() {
        return productRepository.findAll().stream()
                .map(Product::getCategory)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
