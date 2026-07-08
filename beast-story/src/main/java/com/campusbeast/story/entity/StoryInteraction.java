package com.campusbeast.story.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_story_interaction")
public class StoryInteraction extends BaseEntity {

    private Long chapterId;

    private Long studentId;

    private String studentInput;

    private String aiResponse;

    private String emotionType;

    private Integer emotionValue;

}