package com.sicau.iot.knowledgebase.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sicau.iot.knowledgebase.common.ErrorCode;
import com.sicau.iot.knowledgebase.common.UserContext;
import com.sicau.iot.knowledgebase.dto.request.CategoryRequest;
import com.sicau.iot.knowledgebase.dto.response.CategoryResponse;
import com.sicau.iot.knowledgebase.entity.Category;
import com.sicau.iot.knowledgebase.exception.BusinessException;
import com.sicau.iot.knowledgebase.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<CategoryResponse> list() {
        return categoryMapper.selectWithArticleCount();
    }

    public CategoryResponse create(CategoryRequest request) {
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getName, request.getName()));
        if (count > 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "分类名称已存在");
        }

        Category category = new Category();
        category.setName(request.getName());
        category.setCreatedBy(UserContext.getUserId());
        try {
            categoryMapper.insert(category);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(ErrorCode.CONFLICT, "分类名称已存在");
        }

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .articleCount(0L)
                .build();
    }
}
