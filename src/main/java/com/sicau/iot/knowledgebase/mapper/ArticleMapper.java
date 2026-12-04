package com.sicau.iot.knowledgebase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sicau.iot.knowledgebase.dto.response.ArticleListResponse;
import com.sicau.iot.knowledgebase.dto.response.ArticleTagPair;
import com.sicau.iot.knowledgebase.dto.response.TagResponse;
import com.sicau.iot.knowledgebase.entity.Article;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ArticleMapper extends BaseMapper<Article> {

    long countByCategoryId(@Param("categoryId") Long categoryId);

    Page<ArticleListResponse> selectArticlePage(Page<ArticleListResponse> page,
                                                @Param("categoryId") Long categoryId,
                                                @Param("tagId") Long tagId);

    List<ArticleTagPair> selectTagPairsByArticleIds(@Param("articleIds") List<Long> articleIds);

    List<TagResponse> selectTagsWithUsageByArticleId(@Param("articleId") Long articleId);
}
