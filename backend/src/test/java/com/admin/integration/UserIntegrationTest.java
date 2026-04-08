package com.admin.integration;

import com.admin.dto.UserDTO;
import com.admin.entity.User;
import com.admin.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("用户管理集成测试")
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    private static String createdUserId;

    @BeforeEach
    void setUp() {
        // 清理测试数据，保留admin用户
    }

    @Test
    @Order(1)
    @DisplayName("集成测试 - 创建用户")
    void createUser_Integration() throws Exception {
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername("integrationuser");
        userDTO.setPassword("password123");
        userDTO.setEmail("integration@test.com");
        userDTO.setPhone("13800138001");
        userDTO.setRole("USER");
        userDTO.setStatus("ACTIVE");

        MvcResult result = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("integrationuser"))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        // 提取创建的用户ID用于后续测试
        createdUserId = objectMapper.readTree(response).path("data").path("id").asText();
        assertThat(createdUserId).isNotEmpty();
    }

    @Test
    @Order(2)
    @DisplayName("集成测试 - 获取用户列表")
    void getUsers_Integration() throws Exception {
        mockMvc.perform(get("/api/users")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.list").isArray());
    }

    @Test
    @Order(3)
    @DisplayName("集成测试 - 根据ID获取用户")
    void getUserById_Integration() throws Exception {
        if (createdUserId == null) {
            // 如果没有创建用户，先创建一个
            createUser_Integration();
        }

        mockMvc.perform(get("/api/users/" + createdUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("integrationuser"));
    }

    @Test
    @Order(4)
    @DisplayName("集成测试 - 更新用户")
    void updateUser_Integration() throws Exception {
        if (createdUserId == null) {
            createUser_Integration();
        }

        UserDTO updateDTO = new UserDTO();
        updateDTO.setUsername("updateduser");
        updateDTO.setEmail("updated@test.com");
        updateDTO.setPhone("13900139001");
        updateDTO.setRole("USER");
        updateDTO.setStatus("ACTIVE");

        mockMvc.perform(put("/api/users/" + createdUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("updateduser"));
    }

    @Test
    @Order(5)
    @DisplayName("集成测试 - 搜索用户")
    void searchUsers_Integration() throws Exception {
        mockMvc.perform(get("/api/users")
                        .param("keyword", "updated")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    @DisplayName("集成测试 - 删除用户")
    void deleteUser_Integration() throws Exception {
        if (createdUserId == null) {
            createUser_Integration();
        }

        mockMvc.perform(delete("/api/users/" + createdUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("删除成功"));

        // 验证用户已被删除
        mockMvc.perform(get("/api/users/" + createdUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户不存在"));
    }

    @Test
    @Order(7)
    @DisplayName("集成测试 - 创建重复用户名")
    void createDuplicateUser_Integration() throws Exception {
        // 先创建一个用户
        UserDTO userDTO = new UserDTO();
        userDTO.setUsername("duplicatetest");
        userDTO.setPassword("password123");
        userDTO.setEmail("dup1@test.com");
        userDTO.setPhone("13800138002");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk());

        // 尝试创建相同用户名的用户
        userDTO.setEmail("dup2@test.com");
        userDTO.setPhone("13800138003");

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").value("用户名已存在"));
    }
}
