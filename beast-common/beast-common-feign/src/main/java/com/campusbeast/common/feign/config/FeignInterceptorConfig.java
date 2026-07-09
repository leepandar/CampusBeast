package com.campusbeast.common.feign.config;

import com.campusbeast.common.feign.interceptor.BeastFeignRequestInterceptor;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 拦截器配置
 * 注册 BeastFeignRequestInterceptor 实现 Token 透传和内部调用标记
 */
@Configuration
public class FeignInterceptorConfig {

    @Bean
    public RequestInterceptor beastFeignRequestInterceptor() {
        return new BeastFeignRequestInterceptor();
    }

}
