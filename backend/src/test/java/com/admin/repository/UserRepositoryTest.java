package com.admin.repository;

import com.admin.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@DisplayName("用户仓库测试")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user001");
        testUser.setUsername("testuser");
        testUser.setPassword("password123");
        testUser.setEmail("test@example.com");
        testUser.setRole("USER");
        testUser.setStatus("ACTIVE");
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("查询所有用户")
    void findAll() {
        entityManager.persist(testUser);
        entityManager.flush();

        List<User> result = userRepository.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("根据ID查询用户 - 存在")
    void findById_Exists() {
        entityManager.persist(testUser);
        entityManager.flush();

        Optional<User> result = userRepository.findById("user001");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("根据ID查询用户 - 不存在")
    void findById_NotExists() {
        Optional<User> result = userRepository.findById("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("根据用户名查询用户 - 存在")
    void findByUsername_Exists() {
        entityManager.persist(testUser);
        entityManager.flush();

        Optional<User> result = userRepository.findByUsername("testuser");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo("user001");
    }

    @Test
    @DisplayName("根据用户名查询用户 - 不存在")
    void findByUsername_NotExists() {
        Optional<User> result = userRepository.findByUsername("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("保存用户 - 新用户")
    void save_NewUser() {
        User newUser = new User();
        newUser.setId("user002");
        newUser.setUsername("newuser");
        newUser.setPassword("password");
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(LocalDateTime.now());

        User saved = userRepository.save(newUser);

        assertThat(saved.getId()).isEqualTo("user002");
        assertThat(saved.getUsername()).isEqualTo("newuser");
    }

    @Test
    @DisplayName("保存用户 - 更新现有用户")
    void save_UpdateUser() {
        entityManager.persist(testUser);
        entityManager.flush();

        testUser.setEmail("updated@example.com");
        User updated = userRepository.save(testUser);

        assertThat(updated.getEmail()).isEqualTo("updated@example.com");
    }

    @Test
    @DisplayName("删除用户")
    void deleteById() {
        entityManager.persist(testUser);
        entityManager.flush();

        userRepository.deleteById("user001");

        Optional<User> result = userRepository.findById("user001");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("检查用户名是否存在 - 存在")
    void existsByUsername_Exists() {
        entityManager.persist(testUser);
        entityManager.flush();

        boolean exists = userRepository.existsByUsername("testuser");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查用户名是否存在 - 不存在")
    void existsByUsername_NotExists() {
        boolean exists = userRepository.existsByUsername("nonexistent");

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("检查用户名是否被其他用户占用 - 被占用")
    void existsByUsernameAndIdNot_Exists() {
        User anotherUser = new User();
        anotherUser.setId("user002");
        anotherUser.setUsername("anotheruser");
        anotherUser.setPassword("password");
        anotherUser.setCreatedAt(LocalDateTime.now());
        anotherUser.setUpdatedAt(LocalDateTime.now());
        
        entityManager.persist(testUser);
        entityManager.persist(anotherUser);
        entityManager.flush();

        boolean exists = userRepository.existsByUsernameAndIdNot("testuser", "user002");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查用户名是否被其他用户占用 - 未被占用")
    void existsByUsernameAndIdNot_NotExists() {
        entityManager.persist(testUser);
        entityManager.flush();

        boolean exists = userRepository.existsByUsernameAndIdNot("testuser", "user001");

        assertThat(exists).isFalse();
    }
}
