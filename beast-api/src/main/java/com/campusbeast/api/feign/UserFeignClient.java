package com.campusbeast.api.feign;

import com.campusbeast.common.response.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "beast-user", fallback = UserFeignClientFallback.class)
public interface UserFeignClient {

    @GetMapping("/user/{id}")
    R<Object> getUserById(@PathVariable("id") Long id);

    @GetMapping("/user/internal/username/{username}")
    R<Object> getUserByUsername(@PathVariable("username") String username);

    @PostMapping("/user/register")
    R<Object> register(@RequestBody Map<String, Object> request);

}
