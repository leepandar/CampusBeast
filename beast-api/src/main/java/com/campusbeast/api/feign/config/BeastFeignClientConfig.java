package com.campusbeast.api.feign.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

/**
 * Feign 客户端自动装配
 * 引入 beast-api 的模块自动扫描本包下的所有 Feign 客户端
 */
@Configuration
@EnableFeignClients(basePackages = "com.campusbeast.api.feign")
public class BeastFeignClientConfig {

}
