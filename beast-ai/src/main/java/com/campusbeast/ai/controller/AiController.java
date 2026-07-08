package com.campusbeast.ai.controller;

import com.campusbeast.ai.service.AiService;
import com.campusbeast.common.response.R;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/generate-story")
    public R<String> generateStory(@Validated @RequestBody GenerateStoryRequest request) {
        String response = aiService.generateStoryResponse(request.getPrompt());
        return R.success(response);
    }

    @PostMapping("/generate-image")
    public R<String> generateImage(@Validated @RequestBody GenerateImageRequest request) {
        String imageUrl = aiService.generateImage(request.getPrompt());
        return R.success(imageUrl);
    }

    @Data
    public static class GenerateStoryRequest {
        @NotBlank(message = "Prompt不能为空")
        private String prompt;
    }

    @Data
    public static class GenerateImageRequest {
        @NotBlank(message = "Prompt不能为空")
        private String prompt;
    }

}
