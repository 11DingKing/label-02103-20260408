package com.admin.repository;

import com.admin.entity.User;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("用户仓库测试")
class UserRepositoryTest {

    @Mock
    private JsonRepository jsonRepository;

    @InjectMocks
    private UserRepository userRepository;

    private List<User> testUsers;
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

        testUsers = new ArrayList<>();
        testUsers.add(testUser);
    }

    @Test
    @DisplayName("查询所有用户")
    void findAll() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        List<User> result = userRepository.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("根据ID查询用户 - 存在")
    void findById_Exists() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        Optional<User> result = userRepository.findById("user001");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("根据ID查询用户 - 不存在")
    void findById_NotExists() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        Optional<User> result = userRepository.findById("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("根据用户名查询用户 - 存在")
    void findByUsername_Exists() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        Optional<User> result = userRepository.findByUsername("testuser");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo("user001");
    }

    @Test
    @DisplayName("根据用户名查询用户 - 不存在")
    void findByUsername_NotExists() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        Optional<User> result = userRepository.findByUsername("nonexistent");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("保存用户 - 新用户")
    void save_NewUser() {
        doReturn(new ArrayList<User>()).when(jsonRepository).readList(eq("users.json"), any());
        doNothing().when(jsonRepository).writeList(eq("users.json"), any());

        User newUser = new User();
        newUser.setId("user002");
        newUser.setUsername("newuser");

        userRepository.save(newUser);

        verify(jsonRepository).writeList(eq("users.json"), any());
    }

    @Test
    @DisplayName("保存用户 - 更新现有用户")
    void save_UpdateUser() {
        doReturn(new ArrayList<>(testUsers)).when(jsonRepository).readList(eq("users.json"), any());
        doNothing().when(jsonRepository).writeList(eq("users.json"), any());

        testUser.setEmail("updated@example.com");
        userRepository.save(testUser);

        verify(jsonRepository).writeList(eq("users.json"), any());
    }

    @Test
    @DisplayName("删除用户")
    void deleteById() {
        doReturn(new ArrayList<>(testUsers)).when(jsonRepository).readList(eq("users.json"), any());
        doNothing().when(jsonRepository).writeList(eq("users.json"), any());

        userRepository.deleteById("user001");

        verify(jsonRepository).writeList(eq("users.json"), any());
    }

    @Test
    @DisplayName("检查用户名是否存在 - 存在")
    void existsByUsername_Exists() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        boolean exists = userRepository.existsByUsername("testuser");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查用户名是否存在 - 不存在")
    void existsByUsername_NotExists() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        boolean exists = userRepository.existsByUsername("nonexistent");

        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("检查用户名是否被其他用户占用 - 被占用")
    void existsByUsernameAndIdNot_Exists() {
        User anotherUser = new User();
        anotherUser.setId("user002");
        anotherUser.setUsername("testuser");
        testUsers.add(anotherUser);
        
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        boolean exists = userRepository.existsByUsernameAndIdNot("testuser", "user002");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("检查用户名是否被其他用户占用 - 未被占用")
    void existsByUsernameAndIdNot_NotExists() {
        doReturn(testUsers).when(jsonRepository).readList(eq("users.json"), any());

        boolean exists = userRepository.existsByUsernameAndIdNot("testuser", "user001");

        assertThat(exists).isFalse();
    }
}
