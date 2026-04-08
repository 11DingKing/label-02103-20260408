package com.admin.service;

import com.admin.dto.CategoryDTO;
import com.admin.dto.PageResult;
import com.admin.entity.Category;
import com.admin.exception.BusinessException;
import com.admin.repository.CategoryRepository;
import com.admin.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public PageResult<Category> getList(String keyword, int page, int pageSize) {
        List<Category> all = categoryRepository.findAll();
        
        // 搜索过滤
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.toLowerCase();
            all = all.stream()
                    .filter(c -> c.getName().toLowerCase().contains(kw) ||
                            (c.getDescription() != null && c.getDescription().toLowerCase().contains(kw)))
                    .collect(Collectors.toList());
        }
        
        // 按排序字段和创建时间排序
        all.sort(Comparator.comparing(Category::getSort, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Category::getCreatedAt, Comparator.reverseOrder()));
        
        int total = all.size();
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        
        List<Category> list = start < total ? all.subList(start, end) : List.of();
        return PageResult.of(list, total, page, pageSize);
    }

    public List<Category> getAllActive() {
        return categoryRepository.findAll().stream()
                .filter(c -> "ACTIVE".equals(c.getStatus()))
                .sorted(Comparator.comparing(Category::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
    }

    public Category getById(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));
    }

    public Category create(CategoryDTO dto) {
        // 检查名称是否重复
        if (categoryRepository.findByName(dto.getName()).isPresent()) {
            throw new BusinessException("分类名称已存在");
        }
        
        Category category = new Category();
        category.setId(UUID.randomUUID().toString());
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        category.setStatus(dto.getStatus() != null ? dto.getStatus() : "ACTIVE");
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        
        categoryRepository.save(category);
        log.info("创建分类: {}", category.getName());
        return category;
    }

    public Category update(String id, CategoryDTO dto) {
        Category category = getById(id);
        
        // 检查名称是否重复（排除自己）
        categoryRepository.findByName(dto.getName())
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> {
                    throw new BusinessException("分类名称已存在");
                });
        
        if (StringUtils.hasText(dto.getName())) {
            category.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            category.setDescription(dto.getDescription());
        }
        if (dto.getSort() != null) {
            category.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            category.setStatus(dto.getStatus());
        }
        category.setUpdatedAt(LocalDateTime.now());
        
        categoryRepository.save(category);
        log.info("更新分类: {}", category.getName());
        return category;
    }

    public void delete(String id) {
        Category category = getById(id);
        
        // 检查是否有商品使用该分类
        long count = productRepository.findAll().stream()
                .filter(p -> category.getName().equals(p.getCategory()))
                .count();
        if (count > 0) {
            throw new BusinessException("该分类下有 " + count + " 个商品，无法删除");
        }
        
        categoryRepository.deleteById(id);
        log.info("删除分类: {}", category.getName());
    }
}
