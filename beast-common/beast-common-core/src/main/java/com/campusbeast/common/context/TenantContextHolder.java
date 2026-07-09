package com.campusbeast.common.context;

/**
 * 租户上下文持有者
 * 使用 ThreadLocal 存储当前请求的租户 ID，确保线程安全
 */
public class TenantContextHolder {

    private static final ThreadLocal<Long> TENANT_ID = new ThreadLocal<>();

    /**
     * 设置当前线程的租户 ID
     */
    public static void setTenantId(Long tenantId) {
        TENANT_ID.set(tenantId);
    }

    /**
     * 获取当前线程的租户 ID
     */
    public static Long getTenantId() {
        return TENANT_ID.get();
    }

    /**
     * 清除当前线程的租户 ID（防止线程池复用导致数据泄漏）
     */
    public static void clear() {
        TENANT_ID.remove();
    }

}
