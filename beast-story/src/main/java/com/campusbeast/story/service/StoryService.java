package com.campusbeast.story.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusbeast.story.entity.StoryChapter;
import com.campusbeast.story.entity.StoryInteraction;

import java.util.List;

public interface StoryService extends IService<StoryChapter> {

    List<StoryChapter> getChaptersByBeastId(Long beastId);

    StoryChapter getNextChapter(Long beastId, Integer currentOrder);

    StoryInteraction interact(Long chapterId, Long studentId, String input);

}