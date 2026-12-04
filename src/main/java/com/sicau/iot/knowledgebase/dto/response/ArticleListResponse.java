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
public class ArticleListResponse {

    private Long id;

    private String title;

    private String authorName;

    private String categoryName;

    private List<String> tags;

    private Integer commentCount;

    private LocalDateTime createdAt;
}
