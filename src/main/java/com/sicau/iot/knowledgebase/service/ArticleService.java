package com.sicau.iot.knowledgebase.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sicau.iot.knowledgebase.common.ErrorCode;
import com.sicau.iot.knowledgebase.common.PageResult;
import com.sicau.iot.knowledgebase.common.UserContext;
import com.sicau.iot.knowledgebase.dto.request.ArticleRequest;
import com.sicau.iot.knowledgebase.dto.response.ArticleListResponse;
import com.sicau.iot.knowledgebase.dto.response.ArticleTagPair;
import com.sicau.iot.knowledgebase.entity.Article;
import com.sicau.iot.knowledgebase.entity.ArticleTag;
import com.sicau.iot.knowledgebase.entity.Category;
import com.sicau.iot.knowledgebase.entity.Tag;
import com.sicau.iot.knowledgebase.exception.BusinessException;
import com.sicau.iot.knowledgebase.mapper.ArticleMapper;
import com.sicau.iot.knowledgebase.mapper.ArticleTagMapper;
import com.sicau.iot.knowledgebase.mapper.CategoryMapper;
import com.sicau.iot.knowledgebase.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleTagMapper articleTagMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    @Transactional
    public Long create(ArticleRequest request) {
        if (request.getCategoryId() != null) {
            Category category = categoryMapper.selectById(request.getCategoryId());
            if (category == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
            }
        }

        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setCoverUrl(request.getCoverUrl());
        article.setCategoryId(request.getCategoryId());
        article.setAuthorId(UserContext.getUserId());
        articleMapper.insert(article);

        if (request.getTags() != null) {
            Set<Long> linkedTagIds = new HashSet<>();
            for (String rawName : request.getTags()) {
                if (rawName == null || rawName.isBlank()) {
                    continue;
                }
                Tag tag = findOrCreateTag(rawName.trim());
                if (linkedTagIds.add(tag.getId())) {
                    ArticleTag articleTag = new ArticleTag();
                    articleTag.setArticleId(article.getId());
                    articleTag.setTagId(tag.getId());
                    articleTagMapper.insert(articleTag);
                }
            }
        }
        return article.getId();
    }

    public PageResult<ArticleListResponse> list(int page, int size, Long categoryId, Long tagId) {
        Page<ArticleListResponse> mpPage = new Page<>(page, size);
        articleMapper.selectArticlePage(mpPage, categoryId, tagId);
        List<ArticleListResponse> records = mpPage.getRecords();
        if (!records.isEmpty()) {
            List<Long> articleIds = records.stream().map(ArticleListResponse::getId).toList();
            Map<Long, List<String>> tagNames = articleMapper.selectTagPairsByArticleIds(articleIds).stream()
                    .collect(Collectors.groupingBy(ArticleTagPair::getArticleId,
                            Collectors.mapping(ArticleTagPair::getName, Collectors.toList())));
            records.forEach(record ->
                    record.setTags(tagNames.getOrDefault(record.getId(), List.of())));
        }
        return PageResult.of(records, mpPage.getTotal(), page, size);
    }

    private Tag findOrCreateTag(String name) {
        Tag tag = tagMapper.selectOne(new LambdaQueryWrapper<Tag>().eq(Tag::getName, name));
        if (tag != null) {
            return tag;
        }
        tag = new Tag();
        tag.setName(name);
        try {
            tagMapper.insert(tag);
            return tag;
        } catch (DuplicateKeyException e) {
            return tagMapper.selectOne(new LambdaQueryWrapper<Tag>().eq(Tag::getName, name));
        }
    }
}
