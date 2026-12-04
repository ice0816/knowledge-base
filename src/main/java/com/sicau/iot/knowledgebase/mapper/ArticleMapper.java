package com.sicau.iot.knowledgebase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sicau.iot.knowledgebase.entity.Article;
import org.apache.ibatis.annotations.Param;

public interface ArticleMapper extends BaseMapper<Article> {

    long countByCategoryId(@Param("categoryId") Long categoryId);
}
