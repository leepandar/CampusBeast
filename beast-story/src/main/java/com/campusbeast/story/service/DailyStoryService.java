package com.campusbeast.story.service;

public interface DailyStoryService {

    /**
     * 为所有神兽生成今日剧情（如果还没有的话）
     */
    void generateDailyStories();

    /**
     * 为指定神兽生成今日剧情
     */
    void generateDailyStoryForBeast(Long beastId);

}
