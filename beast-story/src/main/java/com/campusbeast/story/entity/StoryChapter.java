package com.campusbeast.story.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campusbeast.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_story_chapter")
public class StoryChapter extends BaseEntity {

    private String chapterTitle;

    private String chapterContent;

    private Integer chapterOrder;

    private Long beastId;

    private Integer status;

    private String aiGeneratedContent;

}