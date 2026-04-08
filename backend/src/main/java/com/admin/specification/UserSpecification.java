package com.admin.specification;

import com.admin.entity.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public class UserSpecification {
    
    public static Specification<User> searchUsers(String keyword) {
        return (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();
            
            if (StringUtils.hasText(keyword)) {
                String keywordPattern = "%" + keyword + "%";
                Predicate usernamePredicate = criteriaBuilder.like(root.get("username"), keywordPattern);
                Predicate emailPredicate = criteriaBuilder.like(root.get("email"), keywordPattern);
                Predicate phonePredicate = criteriaBuilder.like(root.get("phone"), keywordPattern);
                predicate = criteriaBuilder.and(predicate, 
                    criteriaBuilder.or(usernamePredicate, emailPredicate, phonePredicate));
            }
            
            return predicate;
        };
    }
}
