package com.admin.repository;

import com.admin.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, String>, JpaSpecificationExecutor<Category> {
    
    Optional<Category> findByName(String name);
    
    Optional<Category> findById(String id);
    
    List<Category> findAll();
    
    List<Category> findByStatusOrderBySortAscCreatedAtDesc(String status);
}
