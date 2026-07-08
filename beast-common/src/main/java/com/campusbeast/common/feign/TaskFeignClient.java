package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "beast-task", fallback = TaskFeignClientFallback.class)
public interface TaskFeignClient {

    @GetMapping("/task/list")
    R<Object> getTasks();

    @GetMapping("/task/{id}")
    R<Object> getTaskById(@PathVariable("id") Long id);

}