package com.sicau.iot.knowledgebase.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sicau.iot.knowledgebase.dto.response.TagResponse;
import com.sicau.iot.knowledgebase.entity.Tag;

import java.util.List;

public interface TagMapper extends BaseMapper<Tag> {

    List<TagResponse> selectWithUsageCount();
}
