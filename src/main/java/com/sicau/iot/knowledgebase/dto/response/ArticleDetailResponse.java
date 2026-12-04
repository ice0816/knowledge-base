package com.sicau.iot.knowledgebase.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDetailResponse {

    private Long id;

    private String title;

    private String content;

    private String coverUrl;

    private UserResponse author;

    private CategoryResponse category;

    private List<TagResponse> tags;

    private List<CommentResponse> comments;

    private Integer commentCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
