package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.stereotype.Component;

@Component
public class TaskFeignClientFallback implements TaskFeignClient {

    @Override
    public R<Object> getTasks() {
        return R.error(503, "任务服务暂时不可用");
    }

    @Override
    public R<Object> getTaskById(Long id) {
        return R.error(503, "任务服务暂时不可用");
    }

}