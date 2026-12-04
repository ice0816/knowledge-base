package com.sicau.iot.knowledgebase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sicau.iot.knowledgebase.dto.response.CategoryResponse;
import com.sicau.iot.knowledgebase.entity.Category;

import java.util.List;

public interface CategoryMapper extends BaseMapper<Category> {

    List<CategoryResponse> selectWithArticleCount();
}
