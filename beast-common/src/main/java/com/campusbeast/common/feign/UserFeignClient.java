package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "beast-user", fallback = UserFeignClientFallback.class)
public interface UserFeignClient {

    @GetMapping("/user/{id}")
    R<Object> getUserById(@PathVariable("id") Long id);

    @GetMapping("/user/username/{username}")
    R<Object> getUserByUsername(@PathVariable("username") String username);

}