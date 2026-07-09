package com.campusbeast.common.config;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.campusbeast.common.context.TenantContextHolder;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;

import java.util.HashSet;
import java.util.Set;

/**
 * 多租户处理器
 * 自动为 SQL 添加 tenant_id 条件，实现数据隔离
 */
@Slf4j
public class BeastTenantLineHandler implements TenantLineHandler {

    /**
     * 不需要租户过滤的全局表（小写）
     */
    private static final Set<String> IGNORE_TABLES = new HashSet<>();

    static {
        // 学校（全局组织）
        IGNORE_TABLES.add("t_school");
        // 全局配置表（所有租户共享）
        IGNORE_TABLES.add("t_beast_evolution");
        IGNORE_TABLES.add("t_task");
        IGNORE_TABLES.add("t_achievement");
    }

    @Override
    public Expression getTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            log.warn("当前线程未设置租户 ID，使用默认值 0");
            return new LongValue(0L);
        }
        return new LongValue(tenantId);
    }

    @Override
    public String getTenantIdColumn() {
        return "tenant_id";
    }

    @Override
    public boolean ignoreTable(String tableName) {
        // 忽略全局表（不进行租户过滤）
        return IGNORE_TABLES.contains(tableName.toLowerCase());
    }

}
