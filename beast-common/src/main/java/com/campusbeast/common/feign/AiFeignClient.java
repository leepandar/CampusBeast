package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "beast-ai", fallback = AiFeignClientFallback.class)
public interface AiFeignClient {

    @PostMapping("/ai/generate-story")
    R<String> generateStory(@RequestBody Map<String, String> request);

    @PostMapping("/ai/generate-image")
    R<String> generateImage(@RequestBody Map<String, String> request);

}
