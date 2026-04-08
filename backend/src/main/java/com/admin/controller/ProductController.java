package com.admin.controller;

import com.admin.dto.ApiResponse;
import com.admin.dto.PageResult;
import com.admin.dto.ProductDTO;
import com.admin.entity.Product;
import com.admin.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ApiResponse<PageResult<Product>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Product> result = productService.getProducts(keyword, category, page, pageSize);
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Product> getProductById(@PathVariable String id) {
        Product product = productService.getProductById(id);
        return ApiResponse.success(product);
    }

    @PostMapping
    public ApiResponse<Product> createProduct(@Valid @RequestBody ProductDTO dto) {
        Product product = productService.createProduct(dto);
        return ApiResponse.success("创建成功", product);
    }

    @PutMapping("/{id}")
    public ApiResponse<Product> updateProduct(@PathVariable String id, @Valid @RequestBody ProductDTO dto) {
        Product product = productService.updateProduct(id, dto);
        return ApiResponse.success("更新成功", product);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable String id) {
        productService.deleteProduct(id);
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/categories")
    public ApiResponse<List<String>> getCategories() {
        List<String> categories = productService.getCategories();
        return ApiResponse.success(categories);
    }
}
