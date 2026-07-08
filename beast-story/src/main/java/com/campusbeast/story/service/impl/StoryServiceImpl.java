package com.campusbeast.story.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusbeast.common.feign.AiFeignClient;
import com.campusbeast.common.response.R;
import com.campusbeast.story.entity.StoryChapter;
import com.campusbeast.story.entity.StoryInteraction;
import com.campusbeast.story.mapper.StoryChapterMapper;
import com.campusbeast.story.mapper.StoryInteractionMapper;
import com.campusbeast.story.service.StoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class StoryServiceImpl extends ServiceImpl<StoryChapterMapper, StoryChapter> implements StoryService {

    private final StoryInteractionMapper interactionMapper;
    private final AiFeignClient aiFeignClient;

    public StoryServiceImpl(StoryInteractionMapper interactionMapper, AiFeignClient aiFeignClient) {
        this.interactionMapper = interactionMapper;
        this.aiFeignClient = aiFeignClient;
    }

    @Override
    public List<StoryChapter> getChaptersByBeastId(Long beastId) {
        LambdaQueryWrapper<StoryChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoryChapter::getBeastId, beastId);
        wrapper.eq(StoryChapter::getStatus, 1);
        wrapper.eq(StoryChapter::getDeleted, 0);
        wrapper.orderByAsc(StoryChapter::getChapterOrder);
        return this.list(wrapper);
    }

    @Override
    public StoryChapter getNextChapter(Long beastId, Integer currentOrder) {
        LambdaQueryWrapper<StoryChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StoryChapter::getBeastId, beastId);
        wrapper.eq(StoryChapter::getStatus, 1);
        wrapper.eq(StoryChapter::getDeleted, 0);
        wrapper.gt(StoryChapter::getChapterOrder, currentOrder);
        wrapper.orderByAsc(StoryChapter::getChapterOrder);
        wrapper.last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    @Transactional
    public StoryInteraction interact(Long chapterId, Long studentId, String input) {
        StoryChapter chapter = this.getById(chapterId);
        if (chapter == null) {
            return null;
        }

        String prompt = buildPrompt(chapter, input);

        Map<String, String> request = new HashMap<>();
        request.put("prompt", prompt);
        R<String> aiResponseResult = aiFeignClient.generateStory(request);

        String aiResponse;
        if (aiResponseResult.getCode() == 200 && aiResponseResult.getData() != null) {
            aiResponse = aiResponseResult.getData();
        } else {
            aiResponse = "神兽眨了眨眼睛，似乎在思考着什么...\n\n（AI服务暂时不可用，神兽正在等待你的下一次互动）";
        }

        StoryInteraction interaction = new StoryInteraction();
        interaction.setChapterId(chapterId);
        interaction.setStudentId(studentId);
        interaction.setStudentInput(input);
        interaction.setAiResponse(aiResponse);
        interactionMapper.insert(interaction);

        return interaction;
    }

    private String buildPrompt(StoryChapter chapter, String studentInput) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一个班级神兽成长故事的AI助手。\n");
        prompt.append("当前章节标题：").append(chapter.getChapterTitle()).append("\n");
        prompt.append("章节内容：").append(chapter.getChapterContent()).append("\n");
        prompt.append("学生的输入：").append(studentInput).append("\n");
        prompt.append("请根据章节内容和学生的输入，生成一段连贯的故事回复，推动剧情发展。");
        return prompt.toString();
    }

}