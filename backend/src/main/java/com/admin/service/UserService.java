package com.admin.service;

import com.admin.dto.PageResult;
import com.admin.dto.UserDTO;
import com.admin.dto.UserResponseDTO;
import com.admin.entity.User;
import com.admin.exception.BusinessException;
import com.admin.repository.UserRepository;
import com.admin.specification.UserSpecification;
import com.admin.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordUtil passwordUtil;

    public PageResult<UserResponseDTO> getUsers(String keyword, int page, int pageSize) {
        Specification<User> spec = UserSpecification.searchUsers(keyword);
        Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        Page<User> userPage = userRepository.findAll(spec, pageable);
        
        List<UserResponseDTO> dtoList = userPage.getContent().stream()
                .map(UserResponseDTO::fromEntity)
                .collect(Collectors.toList());
        
        return PageResult.of(dtoList, userPage.getTotalElements(), page, pageSize);
    }

    public UserResponseDTO getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return UserResponseDTO.fromEntity(user);
    }

    public UserResponseDTO createUser(UserDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);
        user.setId(UUID.randomUUID().toString().replace("-", "").substring(0, 8));
        user.setPassword(passwordUtil.encode(dto.getPassword()));
        user.setRole(StringUtils.hasText(dto.getRole()) ? dto.getRole() : "USER");
        user.setStatus(StringUtils.hasText(dto.getStatus()) ? dto.getStatus() : "ACTIVE");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        log.info("创建用户成功: {}", user.getUsername());
        
        return UserResponseDTO.fromEntity(user);
    }

    public UserResponseDTO updateUser(String id, UserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (userRepository.existsByUsernameAndIdNot(dto.getUsername(), id)) {
            throw new BusinessException("用户名已存在");
        }

        user.setUsername(dto.getUsername());
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordUtil.encode(dto.getPassword()));
        }
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        if (StringUtils.hasText(dto.getRole())) {
            user.setRole(dto.getRole());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            user.setStatus(dto.getStatus());
        }
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        log.info("更新用户成功: {}", user.getUsername());
        
        return UserResponseDTO.fromEntity(user);
    }

    public void deleteUser(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("不能删除管理员账号");
        }
        
        userRepository.deleteById(id);
        log.info("删除用户成功: {}", user.getUsername());
    }
}
