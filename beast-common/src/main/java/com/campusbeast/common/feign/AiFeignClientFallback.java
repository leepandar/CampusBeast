package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AiFeignClientFallback implements AiFeignClient {

    @Override
    public R<String> generateStory(Map<String, String> request) {
        return R.error(503, "AI服务暂时不可用");
    }

    @Override
    public R<String> generateImage(Map<String, String> request) {
        return R.error(503, "AI服务暂时不可用");
    }

}
