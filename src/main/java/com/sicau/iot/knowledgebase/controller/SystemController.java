package com.sicau.iot.knowledgebase.controller;

import com.sicau.iot.knowledgebase.common.ApiResponse;
import com.sicau.iot.knowledgebase.dto.response.SystemInfoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class SystemController {

    private final Environment environment;

    private final LocalDateTime startupTime = LocalDateTime.now();

    @GetMapping("/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.success(Map.of("status", "UP"));
    }

    @GetMapping("/api/v1/info")
    public ApiResponse<SystemInfoResponse> info() {
        return ApiResponse.success(SystemInfoResponse.builder()
                .appName(environment.getProperty("spring.application.name", "knowledge-base"))
                .version(environment.getProperty("app.version", "1.0.0"))
                .javaVersion(System.getProperty("java.version"))
                .techStack("Spring Boot 3.2.5 + MyBatis-Plus 3.5.7 + MySQL 8.0")
                .startupTime(startupTime)
                .build());
    }
}
