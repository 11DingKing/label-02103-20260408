package com.admin.controller;

import com.admin.dto.ApiResponse;
import com.admin.dto.CategoryDTO;
import com.admin.dto.PageResult;
import com.admin.entity.Category;
import com.admin.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ApiResponse<PageResult<Category>> getList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(categoryService.getList(keyword, page, pageSize));
    }

    @GetMapping("/active")
    public ApiResponse<List<Category>> getActiveList() {
        return ApiResponse.success(categoryService.getAllActive());
    }

    @GetMapping("/{id}")
    public ApiResponse<Category> getById(@PathVariable String id) {
        return ApiResponse.success(categoryService.getById(id));
    }

    @PostMapping
    public ApiResponse<Category> create(@RequestBody CategoryDTO dto) {
        return ApiResponse.success("创建成功", categoryService.create(dto));
    }

    @PutMapping("/{id}")
    public ApiResponse<Category> update(@PathVariable String id, @RequestBody CategoryDTO dto) {
        return ApiResponse.success("更新成功", categoryService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String id) {
        categoryService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
