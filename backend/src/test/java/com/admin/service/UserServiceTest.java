package com.admin.service;

import com.admin.dto.PageResult;
import com.admin.dto.UserDTO;
import com.admin.dto.UserResponseDTO;
import com.admin.entity.User;
import com.admin.exception.BusinessException;
import com.admin.repository.UserRepository;
import com.admin.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务测试")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordUtil passwordUtil;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private UserDTO testUserDTO;
    private List<User> userList;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user001");
        testUser.setUsername("testuser");
        testUser.setPassword("$2a$10$hashedpassword");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setRole("USER");
        testUser.setStatus("ACTIVE");
        testUser.setCreatedAt(LocalDateTime.now());
        testUser.setUpdatedAt(LocalDateTime.now());

        testUserDTO = new UserDTO();
        testUserDTO.setUsername("newuser");
        testUserDTO.setPassword("newpassword");
        testUserDTO.setEmail("new@example.com");
        testUserDTO.setPhone("13900139000");
        testUserDTO.setRole("USER");
        testUserDTO.setStatus("ACTIVE");

        userList = new ArrayList<>();
        userList.add(testUser);
    }

    @Test
    @DisplayName("获取用户列表 - 无过滤条件")
    void getUsers_NoFilter() {
        when(userRepository.findAll()).thenReturn(userList);

        PageResult<UserResponseDTO> result = userService.getUsers(null, 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("获取用户列表 - 关键字过滤")
    void getUsers_WithKeyword() {
        when(userRepository.findAll()).thenReturn(userList);

        PageResult<UserResponseDTO> result = userService.getUsers("test", 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @DisplayName("获取用户列表 - 关键字不匹配")
    void getUsers_KeywordNotMatch() {
        when(userRepository.findAll()).thenReturn(userList);

        PageResult<UserResponseDTO> result = userService.getUsers("nonexistent", 1, 10);

        assertThat(result).isNotNull();
        assertThat(result.getTotal()).isEqualTo(0);
    }

    @Test
    @DisplayName("获取用户列表 - 分页测试")
    void getUsers_Pagination() {
        List<User> manyUsers = new ArrayList<>();
        for (int i = 0; i < 25; i++) {
            User user = new User();
            user.setId("user" + i);
            user.setUsername("user" + i);
            user.setCreatedAt(LocalDateTime.now().minusDays(i));
            manyUsers.add(user);
        }
        when(userRepository.findAll()).thenReturn(manyUsers);

        PageResult<UserResponseDTO> page1 = userService.getUsers(null, 1, 10);
        PageResult<UserResponseDTO> page2 = userService.getUsers(null, 2, 10);
        PageResult<UserResponseDTO> page3 = userService.getUsers(null, 3, 10);

        assertThat(page1.getList()).hasSize(10);
        assertThat(page2.getList()).hasSize(10);
        assertThat(page3.getList()).hasSize(5);
        assertThat(page1.getTotal()).isEqualTo(25);
    }

    @Test
    @DisplayName("根据ID获取用户 - 成功")
    void getUserById_Success() {
        when(userRepository.findById("user001")).thenReturn(Optional.of(testUser));

        UserResponseDTO user = userService.getUserById("user001");

        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("根据ID获取用户 - 用户不存在")
    void getUserById_NotFound() {
        when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById("nonexistent"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户不存在");
    }

    @Test
    @DisplayName("创建用户 - 成功")
    void createUser_Success() {
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(passwordUtil.encode("newpassword")).thenReturn("$2a$10$encodedpassword");
        doNothing().when(userRepository).save(any(User.class));

        UserResponseDTO user = userService.createUser(testUserDTO);

        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("newuser");
        assertThat(user.getId()).isNotNull();
        verify(userRepository).save(any(User.class));
        verify(passwordUtil).encode("newpassword");
    }

    @Test
    @DisplayName("创建用户 - 用户名已存在")
    void createUser_UsernameExists() {
        when(userRepository.existsByUsername("newuser")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(testUserDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名已存在");
    }

    @Test
    @DisplayName("更新用户 - 成功")
    void updateUser_Success() {
        when(userRepository.findById("user001")).thenReturn(Optional.of(testUser));
        when(userRepository.existsByUsernameAndIdNot("newuser", "user001")).thenReturn(false);
        when(passwordUtil.encode("newpassword")).thenReturn("$2a$10$newencodedpassword");
        doNothing().when(userRepository).save(any(User.class));

        UserResponseDTO user = userService.updateUser("user001", testUserDTO);

        assertThat(user).isNotNull();
        assertThat(user.getUsername()).isEqualTo("newuser");
        verify(userRepository).save(any(User.class));
        verify(passwordUtil).encode("newpassword");
    }

    @Test
    @DisplayName("更新用户 - 用户不存在")
    void updateUser_NotFound() {
        when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUser("nonexistent", testUserDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户不存在");
    }

    @Test
    @DisplayName("更新用户 - 用户名已被占用")
    void updateUser_UsernameExists() {
        when(userRepository.findById("user001")).thenReturn(Optional.of(testUser));
        when(userRepository.existsByUsernameAndIdNot("newuser", "user001")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser("user001", testUserDTO))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户名已存在");
    }

    @Test
    @DisplayName("删除用户 - 成功")
    void deleteUser_Success() {
        when(userRepository.findById("user001")).thenReturn(Optional.of(testUser));
        doNothing().when(userRepository).deleteById("user001");

        userService.deleteUser("user001");

        verify(userRepository).deleteById("user001");
    }

    @Test
    @DisplayName("删除用户 - 用户不存在")
    void deleteUser_NotFound() {
        when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser("nonexistent"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("用户不存在");
    }

    @Test
    @DisplayName("删除用户 - 不能删除管理员")
    void deleteUser_CannotDeleteAdmin() {
        testUser.setUsername("admin");
        when(userRepository.findById("user001")).thenReturn(Optional.of(testUser));

        assertThatThrownBy(() -> userService.deleteUser("user001"))
                .isInstanceOf(BusinessException.class)
                .hasMessage("不能删除管理员账号");
    }
}
