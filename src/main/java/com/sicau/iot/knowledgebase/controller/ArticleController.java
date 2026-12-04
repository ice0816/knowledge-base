package com.sicau.iot.knowledgebase.controller;

import com.sicau.iot.knowledgebase.common.ApiResponse;
import com.sicau.iot.knowledgebase.dto.request.ArticleRequest;
import com.sicau.iot.knowledgebase.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody ArticleRequest request) {
        return ApiResponse.success(articleService.create(request));
    }
}
