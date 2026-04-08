package com.admin.specification;

import com.admin.entity.Product;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class ProductSpecification {
    
    public static Specification<Product> searchProducts(String keyword, String category) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();
            
            if (StringUtils.hasText(keyword)) {
                String keywordPattern = "%" + keyword + "%";
                Predicate namePredicate = criteriaBuilder.like(root.get("name"), keywordPattern);
                Predicate descPredicate = criteriaBuilder.like(root.get("description"), keywordPattern);
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.or(namePredicate, descPredicate));
            }
            
            if (StringUtils.hasText(category)) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("category"), category));
            }
            
            return predicate;
        };
    }
}
