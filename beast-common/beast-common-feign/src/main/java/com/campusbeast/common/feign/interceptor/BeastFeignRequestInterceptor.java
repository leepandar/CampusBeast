package com.campusbeast.common.feign.interceptor;

import com.campusbeast.common.constant.TenantConstants;
import com.campusbeast.common.context.TenantContextHolder;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign 请求拦截器
 * 1. 透传 Authorization 请求头（实现微服务间用户身份传递）
 * 2. 添加 FROM 标记（标识内部调用，目标服务可据此跳过鉴权）
 * 3. 透传 TENANT-ID 请求头（多租户数据隔离）
 */
@Slf4j
public class BeastFeignRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        // 非 Web 线程（如定时任务、MQ 消费者）直接添加内部调用标记
        if (attributes == null) {
            template.header(TenantConstants.FROM_HEADER, TenantConstants.FROM_IN);
            // 从 TenantContextHolder 获取租户 ID（定时任务/MQ 场景）
            Long tenantId = TenantContextHolder.getTenantId();
            if (tenantId != null) {
                template.header(TenantConstants.TENANT_HEADER, String.valueOf(tenantId));
            }
            return;
        }

        HttpServletRequest request = attributes.getRequest();

        // 透传 Authorization 头
        String authorization = request.getHeader("Authorization");
        if (authorization != null) {
            template.header("Authorization", authorization);
        }

        // 添加内部调用标记
        template.header(TenantConstants.FROM_HEADER, TenantConstants.FROM_IN);

        // 透传租户 ID
        String tenantId = request.getHeader(TenantConstants.TENANT_HEADER);
        if (tenantId != null) {
            template.header(TenantConstants.TENANT_HEADER, tenantId);
        }
    }

}
