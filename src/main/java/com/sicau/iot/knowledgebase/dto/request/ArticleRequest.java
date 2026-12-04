package com.sicau.iot.knowledgebase.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ArticleRequest {

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    @NotBlank(message = "正文不能为空")
    private String content;

    @Size(max = 500, message = "封面地址长度不能超过500个字符")
    private String coverUrl;

    private Long categoryId;

    private List<String> tags;
}
