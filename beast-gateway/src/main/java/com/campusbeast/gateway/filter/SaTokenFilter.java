package com.campusbeast.gateway.filter;

import cn.dev33.satoken.reactor.filter.SaTokenReactorFilter;
import cn.dev33.satoken.util.SaTokenConsts;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SaTokenFilter {

    @Bean
    public SaTokenReactorFilter getSaTokenReactorFilter() {
        SaTokenReactorFilter filter = new SaTokenReactorFilter();
        filter.setLoginUrl("/api/auth/login");
        filter.setExcludePathList("/api/auth/login", "/api/auth/register", "/actuator/**");
        return filter;
    }

}