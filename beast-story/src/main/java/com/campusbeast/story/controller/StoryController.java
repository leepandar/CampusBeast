package com.campusbeast.story.controller;

import com.campusbeast.common.exception.BusinessException;
import com.campusbeast.common.response.R;
import com.campusbeast.story.entity.StoryChapter;
import com.campusbeast.story.entity.StoryInteraction;
import com.campusbeast.story.service.StoryService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/story")
public class StoryController {

    private final StoryService storyService;

    public StoryController(StoryService storyService) {
        this.storyService = storyService;
    }

    @GetMapping("/beast/{beastId}/chapters")
    public R<List<StoryChapter>> getChaptersByBeastId(@PathVariable Long beastId) {
        List<StoryChapter> chapters = storyService.getChaptersByBeastId(beastId);
        return R.success(chapters);
    }

    @GetMapping("/chapter/{id}")
    public R<StoryChapter> getChapterById(@PathVariable Long id) {
        StoryChapter chapter = storyService.getById(id);
        if (chapter == null) {
            throw new BusinessException(404, "章节不存在");
        }
        return R.success(chapter);
    }

    @GetMapping("/beast/{beastId}/next-chapter")
    public R<StoryChapter> getNextChapter(@PathVariable Long beastId, @RequestParam(required = false) Integer currentOrder) {
        StoryChapter chapter = storyService.getNextChapter(beastId, currentOrder != null ? currentOrder : 0);
        if (chapter == null) {
            throw new BusinessException(404, "没有更多章节");
        }
        return R.success(chapter);
    }

    @PostMapping("/interact")
    public R<StoryInteraction> interact(@Validated @RequestBody InteractRequest request) {
        StoryInteraction interaction = storyService.interact(request.getChapterId(), request.getStudentId(), request.getInput());
        if (interaction == null) {
            throw new BusinessException(400, "交互失败");
        }
        return R.success("交互成功", interaction);
    }

    @Data
    public static class InteractRequest {
        @NotNull(message = "章节ID不能为空")
        private Long chapterId;

        @NotNull(message = "学生ID不能为空")
        private Long studentId;

        @NotBlank(message = "输入内容不能为空")
        private String input;
    }

}