package com.sicau.iot.knowledgebase.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sicau.iot.knowledgebase.common.ErrorCode;
import com.sicau.iot.knowledgebase.common.UserContext;
import com.sicau.iot.knowledgebase.dto.request.CommentRequest;
import com.sicau.iot.knowledgebase.dto.response.CommentResponse;
import com.sicau.iot.knowledgebase.entity.Article;
import com.sicau.iot.knowledgebase.entity.Comment;
import com.sicau.iot.knowledgebase.entity.User;
import com.sicau.iot.knowledgebase.exception.BusinessException;
import com.sicau.iot.knowledgebase.mapper.ArticleMapper;
import com.sicau.iot.knowledgebase.mapper.CommentMapper;
import com.sicau.iot.knowledgebase.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final ArticleMapper articleMapper;




    private final UserMapper userMapper;

    @Transactional
    public CommentResponse create(CommentRequest request) {
        Article article = articleMapper.selectById(request.getArticleId());
        if (article == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文章不存在");
        }

        Long userId = UserContext.getUserId();
        Comment comment = new Comment();
        comment.setContent(request.getContent());
        comment.setArticleId(request.getArticleId());
        comment.setUserId(userId);
        commentMapper.insert(comment);

        articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getId, request.getArticleId())
                .setSql("comment_count = comment_count + 1"));

        User user = userMapper.selectById(userId);
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .userId(userId)
                .username(user.getUsername())
                .createdAt(comment.getCreatedAt())
                .build();
    }

    @Transactional
    public void delete(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "评论不存在");
        }

        Long userId = UserContext.getUserId();
        boolean isCommentAuthor = comment.getUserId().equals(userId);
        if (!isCommentAuthor) {
            Article article = articleMapper.selectById(comment.getArticleId());
            boolean isArticleAuthor = article != null && article.getAuthorId().equals(userId);
            if (!isArticleAuthor) {
                throw new BusinessException(ErrorCode.FORBIDDEN, "无权删除该评论");
            }
        }

        commentMapper.deleteById(id);
        articleMapper.update(null, new LambdaUpdateWrapper<Article>()
                .eq(Article::getId, comment.getArticleId())
                .setSql("comment_count = comment_count - 1"));
    }
}
