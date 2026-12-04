package com.sicau.iot.knowledgebase.controller;

import com.sicau.iot.knowledgebase.common.ApiResponse;
import com.sicau.iot.knowledgebase.dto.request.LoginRequest;
import com.sicau.iot.knowledgebase.dto.request.RegisterRequest;
import com.sicau.iot.knowledgebase.dto.response.LoginResponse;
import com.sicau.iot.knowledgebase.dto.response.UserResponse;
import com.sicau.iot.knowledgebase.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.success(authService.me());
    }
}
