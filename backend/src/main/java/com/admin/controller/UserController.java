package com.admin.controller;

import com.admin.dto.ApiResponse;
import com.admin.dto.PageResult;
import com.admin.dto.UserDTO;
import com.admin.dto.UserResponseDTO;
import com.admin.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ApiResponse<PageResult<UserResponseDTO>> getUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<UserResponseDTO> result = userService.getUsers(keyword, page, pageSize);
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<UserResponseDTO> getUserById(@PathVariable String id) {
        UserResponseDTO user = userService.getUserById(id);
        return ApiResponse.success(user);
    }

    @PostMapping
    public ApiResponse<UserResponseDTO> createUser(@Valid @RequestBody UserDTO dto) {
        UserResponseDTO user = userService.createUser(dto);
        return ApiResponse.success("创建成功", user);
    }

    @PutMapping("/{id}")
    public ApiResponse<UserResponseDTO> updateUser(@PathVariable String id, @Valid @RequestBody UserDTO dto) {
        UserResponseDTO user = userService.updateUser(id, dto);
        return ApiResponse.success("更新成功", user);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable String id) {
        userService.deleteUser(id);
        return ApiResponse.success("删除成功", null);
    }
}
