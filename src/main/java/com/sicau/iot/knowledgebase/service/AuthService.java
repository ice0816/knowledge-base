package com.sicau.iot.knowledgebase.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sicau.iot.knowledgebase.common.ErrorCode;
import com.sicau.iot.knowledgebase.common.UserContext;
import com.sicau.iot.knowledgebase.dto.request.LoginRequest;
import com.sicau.iot.knowledgebase.dto.request.RegisterRequest;
import com.sicau.iot.knowledgebase.dto.response.LoginResponse;
import com.sicau.iot.knowledgebase.dto.response.UserResponse;
import com.sicau.iot.knowledgebase.entity.User;
import com.sicau.iot.knowledgebase.exception.BusinessException;
import com.sicau.iot.knowledgebase.mapper.UserMapper;
import com.sicau.iot.knowledgebase.util.JwtUtil;
import com.sicau.iot.knowledgebase.util.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final PasswordUtil passwordUtil;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null || !passwordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return LoginResponse.builder()
                .token(token)
                .user(toResponse(user))
                .build();
    }

    public UserResponse me() {
        User user = userMapper.selectById(UserContext.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "用户不存在");
        }
        return toResponse(user);
    }

    public UserResponse register(RegisterRequest request) {
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordUtil.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在");
        }

        User saved = userMapper.selectById(user.getId());
        return toResponse(saved);
    }

    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
