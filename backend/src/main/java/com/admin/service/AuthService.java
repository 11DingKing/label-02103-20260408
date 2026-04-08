package com.admin.service;

import com.admin.dto.LoginRequest;
import com.admin.dto.LoginResponse;
import com.admin.entity.User;
import com.admin.exception.BusinessException;
import com.admin.repository.UserRepository;
import com.admin.util.JwtUtil;
import com.admin.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordUtil passwordUtil;

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        // 使用BCrypt验证密码（兼容明文密码用于过渡期）
        if (!passwordUtil.matches(request.getPassword(), user.getPassword())) {
            log.warn("用户登录失败，密码错误: {}", request.getUsername());
            throw new BusinessException("用户名或密码错误");
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            log.warn("用户登录失败，账号已禁用: {}", request.getUsername());
            throw new BusinessException("账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        log.info("用户登录成功: {}", user.getUsername());
        
        return new LoginResponse(token, user.getUsername(), user.getRole());
    }

    public User getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
