package com.campusbeast.ai.service.impl;

import com.campusbeast.ai.config.AiConfig;
import com.campusbeast.ai.service.AiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class AiServiceImpl implements AiService {

    private final AiConfig aiConfig;
    private final RestTemplate restTemplate;

    public AiServiceImpl(AiConfig aiConfig) {
        this.aiConfig = aiConfig;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public String generateStoryResponse(String prompt) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", aiConfig.getModel());
            requestBody.put("prompt", prompt);
            requestBody.put("max_tokens", aiConfig.getMaxTokens());
            requestBody.put("temperature", aiConfig.getTemperature());

            String response = restTemplate.postForObject(aiConfig.getApiUrl(), requestBody, String.class);
            return extractContent(response);
        } catch (Exception e) {
            log.error("AI故事生成失败: {}", e.getMessage());
            return generateFallbackResponse(prompt);
        }
    }

    @Override
    public String generateImage(String prompt) {
        try {
            return "https://example.com/generated-image";
        } catch (Exception e) {
            log.error("AI图片生成失败: {}", e.getMessage());
            return "https://example.com/default-image";
        }
    }

    private String extractContent(String response) {
        if (response == null) {
            return "";
        }
        return response;
    }

    private String generateFallbackResponse(String prompt) {
        return "神兽眨了眨眼睛，似乎在思考着什么...\n\n（AI服务暂时不可用，神兽正在等待你的下一次互动）";
    }

}