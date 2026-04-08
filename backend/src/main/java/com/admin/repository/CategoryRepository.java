package com.admin.repository;

import com.admin.entity.Category;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryRepository {

    private static final String FILENAME = "categories.json";
    private final JsonRepository jsonRepository;

    public List<Category> findAll() {
        return jsonRepository.readList(FILENAME, new TypeReference<>() {});
    }

    public Optional<Category> findById(String id) {
        return findAll().stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    public Optional<Category> findByName(String name) {
        return findAll().stream()
                .filter(c -> c.getName().equals(name))
                .findFirst();
    }

    public void save(Category category) {
        jsonRepository.atomicUpdate(FILENAME, new TypeReference<List<Category>>() {}, categories -> {
            categories.removeIf(c -> c.getId().equals(category.getId()));
            categories.add(category);
            return categories;
        });
    }

    public void deleteById(String id) {
        jsonRepository.atomicUpdate(FILENAME, new TypeReference<List<Category>>() {}, categories -> {
            categories.removeIf(c -> c.getId().equals(id));
            return categories;
        });
    }
}
