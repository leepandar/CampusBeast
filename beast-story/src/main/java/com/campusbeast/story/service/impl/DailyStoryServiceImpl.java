package com.campusbeast.story.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campusbeast.common.feign.AiFeignClient;
import com.campusbeast.common.feign.PetFeignClient;
import com.campusbeast.common.response.R;
import com.campusbeast.story.entity.StoryChapter;
import com.campusbeast.story.mapper.StoryChapterMapper;
import com.campusbeast.story.service.DailyStoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class DailyStoryServiceImpl implements DailyStoryService {

    private final StoryChapterMapper storyChapterMapper;
    private final AiFeignClient aiFeignClient;
    private final PetFeignClient petFeignClient;

    // 事件模板库
    private static final String[] EVENT_TEMPLATES = {
            "发现了一片神秘的领域",
            "遇到了一位智慧的长者",
            "发现了一块蕴含力量的晶石",
            "踏上了一段未知的旅程",
            "感受到了来自远方的召唤",
            "在梦境中看到了古老的预言",
            "发现了一本失落的古籍",
            "遇到了一只受伤的小精灵"
    };

    private static final String[] CHALLENGE_TEMPLATES = {
            "全班完成10个任务",
            "全班累计获得100积分",
            "全班连续3天完成所有日常任务",
            "帮助5位同学完成任务",
            "全班参与率达到90%"
    };

    public DailyStoryServiceImpl(StoryChapterMapper storyChapterMapper,
                                  AiFeignClient aiFeignClient,
                                  PetFeignClient petFeignClient) {
        this.storyChapterMapper = storyChapterMapper;
        this.aiFeignClient = aiFeignClient;
        this.petFeignClient = petFeignClient;
    }

    @Override
    public void generateDailyStories() {
        R<Object> beastListResponse = petFeignClient.getAllBeasts();
        if (beastListResponse.getCode() != 200 || beastListResponse.getData() == null) {
            log.warn("获取神兽列表失败，无法生成每日剧情");
            return;
        }

        List<Map<String, Object>> beasts = (List<Map<String, Object>>) beastListResponse.getData();
        for (Map<String, Object> beastData : beasts) {
            try {
                Long beastId = Long.valueOf(String.valueOf(beastData.get("id")));
                generateDailyStoryForBeast(beastId);
            } catch (Exception e) {
                log.warn("为神兽 {} 生成每日剧情失败: {}", beastData.get("id"), e.getMessage());
            }
        }
    }

    @Override
    public void generateDailyStoryForBeast(Long beastId) {
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);

        // 检查今天是否已经为这只神兽生成过剧情
        LambdaQueryWrapper<StoryChapter> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(StoryChapter::getBeastId, beastId);
        checkWrapper.eq(StoryChapter::getDeleted, 0);
        checkWrapper.like(StoryChapter::getChapterTitle, today);
        Long count = storyChapterMapper.selectCount(checkWrapper);
        if (count > 0) {
            log.debug("神兽 {} 今日剧情已生成，跳过", beastId);
            return;
        }

        // 获取当前最大章节号
        LambdaQueryWrapper<StoryChapter> maxOrderWrapper = new LambdaQueryWrapper<>();
        maxOrderWrapper.eq(StoryChapter::getBeastId, beastId);
        maxOrderWrapper.eq(StoryChapter::getDeleted, 0);
        maxOrderWrapper.orderByDesc(StoryChapter::getChapterOrder);
        maxOrderWrapper.last("LIMIT 1");
        StoryChapter lastChapter = storyChapterMapper.selectOne(maxOrderWrapper);
        int nextOrder = (lastChapter != null) ? lastChapter.getChapterOrder() + 1 : 1;

        // 获取神兽信息
        R<Object> beastResponse = petFeignClient.getBeastById(beastId);
        String beastName = "神兽";
        int beastLevel = 1;
        if (beastResponse.getCode() == 200 && beastResponse.getData() != null) {
            Map<String, Object> beastData = (Map<String, Object>) beastResponse.getData();
            beastName = (String) beastData.getOrDefault("name", "神兽");
            beastLevel = (int) beastData.getOrDefault("level", 1);
        }

        // 构建AI prompt
        String eventTemplate = EVENT_TEMPLATES[new Random().nextInt(EVENT_TEMPLATES.length)];
        String challenge = CHALLENGE_TEMPLATES[new Random().nextInt(CHALLENGE_TEMPLATES.length)];

        String prompt = buildDailyPrompt(beastName, beastLevel, today, eventTemplate, challenge);

        // 调用AI生成剧情
        String aiContent;
        try {
            Map<String, String> request = new HashMap<>();
            request.put("prompt", prompt);
            R<String> aiResponse = aiFeignClient.generateStory(request);
            if (aiResponse.getCode() == 200 && aiResponse.getData() != null) {
                aiContent = aiResponse.getData();
            } else {
                aiContent = generateFallbackStory(beastName, eventTemplate, challenge);
            }
        } catch (Exception e) {
            log.warn("AI生成剧情失败，使用备用剧情: {}", e.getMessage());
            aiContent = generateFallbackStory(beastName, eventTemplate, challenge);
        }

        // 保存章节
        StoryChapter chapter = new StoryChapter();
        chapter.setBeastId(beastId);
        chapter.setChapterTitle(today + " - " + beastName + "的冒险");
        chapter.setChapterContent(aiContent);
        chapter.setChapterOrder(nextOrder);
        chapter.setStatus(1);
        chapter.setAiGeneratedContent(aiContent);
        storyChapterMapper.insert(chapter);

        log.info("每日剧情生成成功: beastId={}, chapter={}, order={}", beastId, chapter.getChapterTitle(), nextOrder);
    }

    private String buildDailyPrompt(String beastName, int level, String date, String event, String challenge) {
        return "你是一个班级神兽成长故事的AI助手。\n" +
                "请为以下神兽生成今天的冒险剧情：\n\n" +
                "神兽名称：" + beastName + "\n" +
                "当前等级：Lv" + level + "\n" +
                "今日日期：" + date + "\n" +
                "今日事件：" + event + "\n" +
                "今日挑战：" + challenge + "\n\n" +
                "要求：\n" +
                "1. 生成一段300字左右的儿童友好冒险故事\n" +
                "2. 故事要积极向上，鼓励学生团结合作\n" +
                "3. 在故事末尾设置一个与今日挑战相关的任务\n" +
                "4. 语言生动有趣，适合小学生阅读";
    }

    private String generateFallbackStory(String beastName, String event, String challenge) {
        return "今天，" + beastName + "在校园里" + event + "。\n\n" +
                "阳光洒在操场上，" + beastName + "感受到了一股温暖的力量。" +
                "它知道，只有和同学们一起努力，才能变得更加强大。\n\n" +
                "「同学们，今天我们的挑战是：" + challenge + "！」" + beastName + "大声说道。\n\n" +
                "大家齐声回应：「一起加油！」\n\n" +
                "（完成今日挑战，神兽将获得丰厚奖励！）";
    }

}
