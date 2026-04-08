package com.admin.repository;

import com.admin.entity.Product;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductRepository {

    private static final String FILENAME = "products.json";
    private final JsonRepository jsonRepository;

    public List<Product> findAll() {
        return jsonRepository.readList(FILENAME, new TypeReference<>() {});
    }

    public Optional<Product> findById(String id) {
        return findAll().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }

    public void save(Product product) {
        jsonRepository.atomicUpdate(FILENAME, new TypeReference<List<Product>>() {}, products -> {
            products.removeIf(p -> p.getId().equals(product.getId()));
            products.add(product);
            return products;
        });
    }

    public void deleteById(String id) {
        jsonRepository.atomicUpdate(FILENAME, new TypeReference<List<Product>>() {}, products -> {
            products.removeIf(p -> p.getId().equals(id));
            return products;
        });
    }

    public boolean existsByName(String name) {
        return findAll().stream()
                .anyMatch(p -> p.getName().equals(name));
    }

    public boolean existsByNameAndIdNot(String name, String id) {
        return findAll().stream()
                .anyMatch(p -> p.getName().equals(name) && !p.getId().equals(id));
    }
}
