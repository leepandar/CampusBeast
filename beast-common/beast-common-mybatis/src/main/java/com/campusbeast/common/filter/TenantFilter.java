package com.campusbeast.common.filter;

import com.campusbeast.common.constant.TenantConstants;
import com.campusbeast.common.context.TenantContextHolder;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 租户过滤器
 * 从请求头提取租户 ID 并设置到上下文，请求结束后清除
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TenantFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        try {
            String tenantIdStr = httpRequest.getHeader(TenantConstants.TENANT_HEADER);
            if (tenantIdStr != null && !tenantIdStr.isEmpty()) {
                try {
                    Long tenantId = Long.parseLong(tenantIdStr);
                    TenantContextHolder.setTenantId(tenantId);
                    log.debug("设置租户 ID: {}", tenantId);
                } catch (NumberFormatException e) {
                    log.warn("无效的租户 ID 格式: {}", tenantIdStr);
                }
            }
            chain.doFilter(request, response);
        } finally {
            // 请求结束后清除租户上下文，防止线程池复用导致数据泄漏
            TenantContextHolder.clear();
        }
    }

}
