package com.admin.service;

import com.admin.dto.CategoryDTO;
import com.admin.dto.PageResult;
import com.admin.entity.Category;
import com.admin.exception.BusinessException;
import com.admin.repository.CategoryRepository;
import com.admin.repository.ProductRepository;
import com.admin.specification.CategorySpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public PageResult<Category> getList(String keyword, int page, int pageSize) {
        Specification<Category> spec = CategorySpecification.searchCategories(keyword);
        Pageable pageable = PageRequest.of(page - 1, pageSize, 
            Sort.by(Sort.Direction.ASC, "sort").and(Sort.by(Sort.Direction.DESC, "createdAt")));
        
        Page<Category> categoryPage = categoryRepository.findAll(spec, pageable);
        
        return PageResult.of(
            categoryPage.getContent(),
            categoryPage.getTotalElements(),
            page,
            pageSize
        );
    }

    public List<Category> getAllActive() {
        return categoryRepository.findByStatusOrderBySortAscCreatedAtDesc("ACTIVE");
    }

    public Category getById(String id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在"));
    }

    public Category create(CategoryDTO dto) {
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
        
        long count = productRepository.countByCategory(category.getName());
        if (count > 0) {
            throw new BusinessException("该分类下有 " + count + " 个商品，无法删除");
        }
        
        categoryRepository.deleteById(id);
        log.info("删除分类: {}", category.getName());
    }
}
