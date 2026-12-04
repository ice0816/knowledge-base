package com.sicau.iot.knowledgebase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sicau.iot.knowledgebase.dto.response.CommentResponse;
import com.sicau.iot.knowledgebase.entity.Comment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {

    List<CommentResponse> selectByArticleId(@Param("articleId") Long articleId);
}
