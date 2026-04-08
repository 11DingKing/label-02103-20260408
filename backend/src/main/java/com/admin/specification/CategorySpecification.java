package com.admin.specification;

import com.admin.entity.Category;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class CategorySpecification {
    
    public static Specification<Category> searchCategories(String keyword) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();
            
            if (StringUtils.hasText(keyword)) {
                String keywordPattern = "%" + keyword.toLowerCase() + "%";
                Predicate namePredicate = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("name")), keywordPattern);
                Predicate descPredicate = criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("description")), keywordPattern);
                predicate = criteriaBuilder.and(predicate, 
                    criteriaBuilder.or(namePredicate, descPredicate));
            }
            
            return predicate;
        };
    }
}
