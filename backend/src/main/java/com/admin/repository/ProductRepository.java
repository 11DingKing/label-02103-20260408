package com.admin.repository;

import com.admin.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    
    boolean existsByName(String name);
    
    boolean existsByNameAndIdNot(String name, String id);
    
    Optional<Product> findById(String id);
    
    List<Product> findAll();
    
    Page<Product> findAll(Specification<Product> spec, Pageable pageable);
    
    long countByCategory(String category);
}
