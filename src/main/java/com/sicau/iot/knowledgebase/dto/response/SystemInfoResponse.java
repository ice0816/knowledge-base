package com.sicau.iot.knowledgebase.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemInfoResponse {

    private String appName;

    private String version;

    private String javaVersion;

    private String techStack;

    private LocalDateTime startupTime;
}
