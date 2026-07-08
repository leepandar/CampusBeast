package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.stereotype.Component;

@Component
public class UserFeignClientFallback implements UserFeignClient {

    @Override
    public R<Object> getUserById(Long id) {
        return R.error(503, "用户服务暂时不可用");
    }

    @Override
    public R<Object> getUserByUsername(String username) {
        return R.error(503, "用户服务暂时不可用");
    }

}