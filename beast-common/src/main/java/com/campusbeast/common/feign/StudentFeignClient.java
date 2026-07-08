package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "beast-class", fallback = StudentFeignClientFallback.class)
public interface StudentFeignClient {

    @GetMapping("/student/{id}")
    R<Object> getStudentById(@PathVariable("id") Long id);

    @PostMapping("/student/{id}/addScore")
    R<Void> addScore(@PathVariable("id") Long id, @RequestParam("score") Integer score);

}
