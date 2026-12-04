package com.sicau.iot.knowledgebase.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sicau.iot.knowledgebase.common.ErrorCode;
import com.sicau.iot.knowledgebase.common.PageResult;
import com.sicau.iot.knowledgebase.common.UserContext;
import com.sicau.iot.knowledgebase.dto.request.ArticleRequest;
import com.sicau.iot.knowledgebase.dto.response.ArticleDetailResponse;
import com.sicau.iot.knowledgebase.dto.response.ArticleListResponse;
import com.sicau.iot.knowledgebase.dto.response.ArticleTagPair;
import com.sicau.iot.knowledgebase.dto.response.CategoryResponse;
import com.sicau.iot.knowledgebase.dto.response.UserResponse;
import com.sicau.iot.knowledgebase.entity.Article;
import com.sicau.iot.knowledgebase.entity.ArticleTag;
import com.sicau.iot.knowledgebase.entity.Category;
import com.sicau.iot.knowledgebase.entity.Comment;
import com.sicau.iot.knowledgebase.entity.Tag;
import com.sicau.iot.knowledgebase.entity.User;
import com.sicau.iot.knowledgebase.exception.BusinessException;
import com.sicau.iot.knowledgebase.mapper.ArticleMapper;
import com.sicau.iot.knowledgebase.mapper.ArticleTagMapper;
import com.sicau.iot.knowledgebase.mapper.CategoryMapper;
import com.sicau.iot.knowledgebase.mapper.CommentMapper;
import com.sicau.iot.knowledgebase.mapper.TagMapper;
import com.sicau.iot.knowledgebase.mapper.UserMapper;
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
    private final UserMapper userMapper;
    private final CommentMapper commentMapper;

    @Transactional
    public Long create(ArticleRequest request) {
        validateCategory(request.getCategoryId());

        Article article = new Article();
        article.setTitle(request.getTitle());
        article.setContent(request.getContent());
        article.setCoverUrl(request.getCoverUrl());
        article.setCategoryId(request.getCategoryId());
        article.setAuthorId(UserContext.getUserId());
        articleMapper.insert(article);

        linkTags(article.getId(), request.getTags());
        return article.getId();
    }

    @Transactional
    public void update(Long id, ArticleRequest request) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        if (!article.getAuthorId().equals(UserContext.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权修改该文章");
        }
        validateCategory(request.getCategoryId());

        articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getId, id)
                .set(Article::getTitle, request.getTitle())
                .set(Article::getContent, request.getContent())
                .set(Article::getCoverUrl, request.getCoverUrl())
                .set(Article::getCategoryId, request.getCategoryId()));

        articleTagMapper.delete(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, id));
        linkTags(id, request.getTags());
    }

    @Transactional
    public void delete(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }
        if (!article.getAuthorId().equals(UserContext.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权删除该文章");
        }
        articleMapper.deleteById(id);
        // 逻辑删除只更新 is_deleted，不会触发外键级联，评论需显式物理删除
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getArticleId, id));
    }

    private void validateCategory(Long categoryId) {
        if (categoryId != null) {
            Category category = categoryMapper.selectById(categoryId);
            if (category == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "分类不存在");
            }
        }
    }

    private void linkTags(Long articleId, List<String> tags) {
        if (tags == null) {
            return;
        }
        Set<Long> linkedTagIds = new HashSet<>();
        for (String rawName : tags) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            Tag tag = findOrCreateTag(rawName.trim());
            if (linkedTagIds.add(tag.getId())) {
                ArticleTag articleTag = new ArticleTag();
                articleTag.setArticleId(articleId);
                articleTag.setTagId(tag.getId());
                articleTagMapper.insert(articleTag);
            }
        }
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

    public ArticleDetailResponse detail(Long id) {
        Article article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }

        User authorEntity = userMapper.selectById(article.getAuthorId());
        UserResponse author = UserResponse.builder()
                .id(authorEntity.getId())
                .username(authorEntity.getUsername())
                .email(authorEntity.getEmail())
                .createdAt(authorEntity.getCreatedAt())
                .build();

        CategoryResponse category = null;
        if (article.getCategoryId() != null) {
            Category categoryEntity = categoryMapper.selectById(article.getCategoryId());
            if (categoryEntity != null) {
                long articleCount = articleMapper.selectCount(
                        new LambdaQueryWrapper<Article>().eq(Article::getCategoryId, categoryEntity.getId()));
                category = CategoryResponse.builder()
                        .id(categoryEntity.getId())
                        .name(categoryEntity.getName())
                        .articleCount(articleCount)
                        .build();
            }
        }

        return ArticleDetailResponse.builder()
                .id(article.getId())
                .title(article.getTitle())
                .content(article.getContent())
                .coverUrl(article.getCoverUrl())
                .author(author)
                .category(category)
                .tags(articleMapper.selectTagsWithUsageByArticleId(id))
                .comments(commentMapper.selectByArticleId(id))
                .commentCount(article.getCommentCount())
                .createdAt(article.getCreatedAt())
                .updatedAt(article.getUpdatedAt())
                .build();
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
