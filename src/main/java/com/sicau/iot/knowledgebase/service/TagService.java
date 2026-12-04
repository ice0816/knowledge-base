package com.sicau.iot.knowledgebase.service;

import com.sicau.iot.knowledgebase.dto.response.TagResponse;
import com.sicau.iot.knowledgebase.mapper.TagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagMapper tagMapper;

    public List<TagResponse> list() {
        return tagMapper.selectWithUsageCount();
    }
}
