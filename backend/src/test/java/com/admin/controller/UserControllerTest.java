package com.admin.controller;

import com.admin.dto.PageResult;
import com.admin.dto.UserDTO;
import com.admin.dto.UserResponseDTO;
import com.admin.exception.BusinessException;
import com.admin.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.springframework.context.annotation.Import;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import({com.admin.exception.GlobalExceptionHandler.class})
@DisplayName("用户控制器测试")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserResponseDTO testUserResponse;
    private UserDTO testUserDTO;
    private PageResult<UserResponseDTO> pageResult;

    @BeforeEach
    void setUp() {
        testUserResponse = new UserResponseDTO();
        testUserResponse.setId("user001");
        testUserResponse.setUsername("testuser");
        testUserResponse.setEmail("test@example.com");
        testUserResponse.setPhone("13800138000");
        testUserResponse.setRole("USER");
        testUserResponse.setStatus("ACTIVE");
        testUserResponse.setCreatedAt(LocalDateTime.now());
        testUserResponse.setUpdatedAt(LocalDateTime.now());

        testUserDTO = new UserDTO();
        testUserDTO.setUsername("newuser");
        testUserDTO.setPassword("password123");
        testUserDTO.setEmail("new@example.com");
        testUserDTO.setPhone("13900139000");
        testUserDTO.setRole("USER");
        testUserDTO.setStatus("ACTIVE");

        pageResult = PageResult.of(List.of(testUserResponse), 1L, 1, 10);
    }

    @Test
    @DisplayName("获取用户列表")
    void getUsers_Success() throws Exception {
        when(userService.getUsers(any(), anyInt(), anyInt())).thenReturn(pageResult);

        mockMvc.perform(get("/api/users")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].username").value("testuser"));
    }

    @Test
    @DisplayName("获取用户列表 - 带关键字")
    void getUsers_WithKeyword() throws Exception {
        when(userService.getUsers(eq("test"), anyInt(), anyInt())).thenReturn(pageResult);

        mockMvc.perform(get("/api/users")
                        .param("keyword", "test")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("根据ID获取用户")
    void getUserById_Success() throws Exception {
        when(userService.getUserById("user001")).thenReturn(testUserResponse);

        mockMvc.perform(get("/api/users/user001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("根据ID获取用户 - 用户不存在")
    void getUserById_NotFound() throws Exception {
        when(userService.getUserById("nonexistent"))
                .thenThrow(new BusinessException("用户不存在"));

        mockMvc.perform(get("/api/users/nonexistent"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户不存在"));
    }

    @Test
    @DisplayName("创建用户成功")
    void createUser_Success() throws Exception {
        when(userService.createUser(any(UserDTO.class))).thenReturn(testUserResponse);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("创建成功"));
    }

    @Test
    @DisplayName("创建用户 - 用户名为空")
    void createUser_UsernameEmpty() throws Exception {
        testUserDTO.setUsername("");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("创建用户 - 邮箱格式错误")
    void createUser_InvalidEmail() throws Exception {
        testUserDTO.setEmail("invalid-email");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("创建用户 - 手机号格式错误")
    void createUser_InvalidPhone() throws Exception {
        testUserDTO.setPhone("12345");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("创建用户 - 用户名已存在")
    void createUser_UsernameExists() throws Exception {
        when(userService.createUser(any(UserDTO.class)))
                .thenThrow(new BusinessException("用户名已存在"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户名已存在"));
    }

    @Test
    @DisplayName("更新用户成功")
    void updateUser_Success() throws Exception {
        when(userService.updateUser(eq("user001"), any(UserDTO.class))).thenReturn(testUserResponse);

        mockMvc.perform(put("/api/users/user001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("更新成功"));
    }

    @Test
    @DisplayName("更新用户 - 用户不存在")
    void updateUser_NotFound() throws Exception {
        when(userService.updateUser(eq("nonexistent"), any(UserDTO.class)))
                .thenThrow(new BusinessException("用户不存在"));

        mockMvc.perform(put("/api/users/nonexistent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户不存在"));
    }

    @Test
    @DisplayName("删除用户成功")
    void deleteUser_Success() throws Exception {
        doNothing().when(userService).deleteUser("user001");

        mockMvc.perform(delete("/api/users/user001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));
    }

    @Test
    @DisplayName("删除用户 - 用户不存在")
    void deleteUser_NotFound() throws Exception {
        doThrow(new BusinessException("用户不存在")).when(userService).deleteUser("nonexistent");

        mockMvc.perform(delete("/api/users/nonexistent"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户不存在"));
    }

    @Test
    @DisplayName("删除用户 - 不能删除管理员")
    void deleteUser_CannotDeleteAdmin() throws Exception {
        doThrow(new BusinessException("不能删除管理员账号")).when(userService).deleteUser("admin001");

        mockMvc.perform(delete("/api/users/admin001"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("不能删除管理员账号"));
    }
}
