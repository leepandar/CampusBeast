---
kind: design
name: 多租户通过 ThreadLocal + MyBatis-Plus TenantLineInterceptor 在共享库中实现
source: session
category: adr
---

# 多租户通过 ThreadLocal + MyBatis-Plus TenantLineInterceptor 在共享库中实现

_来源：70cbcf5 → 1ff2f81 提交周期内记录的编码计划——内容为规划时意图，实现可能滞后或有出入。_

**状态：** accepted

## 背景
项目需要在现有单库基础上支持多租户隔离，要求对业务代码侵入最小，且跨服务调用时能自动透传租户上下文。

## 决策驱动
- 零侵入业务 SQL
- 跨服务调用自动透传
- 复用 Pig 已验证方案降低风险

## 备选方案
- **独立 tenant 微服务 + 网关路由到不同数据库实例** — 优点：物理隔离最彻底；缺点：架构复杂度剧增，需要多套部署、数据同步，不符合当前增量演进节奏
- **ThreadLocal + MP TenantLineInnerInterceptor 在共享库实现** — 优点：业务表只需加 tenant_id 字段，SQL 无感知；Filter 从请求头提取，Feign Interceptor 透传；参考 Pig 成熟方案；缺点：线程复用场景需手动 clear；全局表需显式忽略列表

## 决策
在 beast-common-core 新增 TenantContextHolder（ThreadLocal）和 TenantConstants，在 beast-common-mybatis 注入 BeastTenantLineHandler 和 TenantFilter，并在 beast-common-feign 的 BeastFeignRequestInterceptor 中透传 TENANT-ID 请求头；全局表（school、sys_config 等）通过 ignoreTable 排除。

## 影响
业务模块只需在 BaseEntity 增加 tenantId 字段并开启拦截器即可生效；需确保 Filter finally 块正确清理 ThreadLocal，防止线程池复用导致租户泄漏。