package com.admin.repository;

import com.admin.entity.User;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepository {

    private static final String FILENAME = "users.json";
    private final JsonRepository jsonRepository;

    public List<User> findAll() {
        return jsonRepository.readList(FILENAME, new TypeReference<>() {});
    }

    public Optional<User> findById(String id) {
        return findAll().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    public Optional<User> findByUsername(String username) {
        return findAll().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst();
    }

    public void save(User user) {
        jsonRepository.atomicUpdate(FILENAME, new TypeReference<List<User>>() {}, users -> {
            users.removeIf(u -> u.getId().equals(user.getId()));
            users.add(user);
            return users;
        });
    }

    public void deleteById(String id) {
        jsonRepository.atomicUpdate(FILENAME, new TypeReference<List<User>>() {}, users -> {
            users.removeIf(u -> u.getId().equals(id));
            return users;
        });
    }

    public boolean existsByUsername(String username) {
        return findAll().stream()
                .anyMatch(u -> u.getUsername().equals(username));
    }

    public boolean existsByUsernameAndIdNot(String username, String id) {
        return findAll().stream()
                .anyMatch(u -> u.getUsername().equals(username) && !u.getId().equals(id));
    }
}
