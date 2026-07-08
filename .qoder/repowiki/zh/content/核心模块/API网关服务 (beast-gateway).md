# API网关服务 (beast-gateway)

<cite>
**本文引用的文件**   
- [GatewayApplication.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java)
- [application.yml](file://beast-gateway/src/main/resources/application.yml)
- [bootstrap.yml](file://beast-gateway/src/main/resources/bootstrap.yml)
- [SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
- [FallbackController.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java)
- [pom.xml](file://beast-gateway/pom.xml)
- [SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与扩展指南](#性能与扩展指南)
8. [故障排查与监控](#故障排查与监控)
9. [结论](#结论)

## 简介
本文件为 CampusBeast 项目的 API 网关服务（beast-gateway）提供综合文档。内容涵盖网关的架构设计、路由配置机制、基于 Sa-Token 的鉴权过滤器实现原理、负载均衡与服务发现集成、熔断降级策略，以及扩展开发、性能优化与监控排障建议。读者无需深入源码即可理解整体流程与关键配置项。

## 项目结构
beast-gateway 模块采用 Spring Cloud Gateway 作为网关框架，结合 Nacos 完成服务注册与发现，使用 Sentinel 进行限流与熔断降级，通过 Sa-Token 在网关层统一进行 Token 校验与路径白名单控制，Redis 作为 Sa-Token 的存储后端。

```mermaid
graph TB
Client["客户端"] --> GW["beast-gateway<br/>Spring Cloud Gateway"]
GW --> Auth["beast-auth"]
GW --> User["beast-user"]
GW --> ClassSvc["beast-class"]
GW --> Pet["beast-pet"]
GW --> Task["beast-task"]
GW --> Story["beast-story"]
GW --> AI["beast-ai"]
GW -.-> Nacos["Nacos 注册中心/配置中心"]
GW -.-> Redis["Redis(令牌存储)"]
GW -.-> Sentinel["Sentinel 控制台/探针"]
```

图表来源
- [application.yml:1-99](file://beast-gateway/src/main/resources/application.yml#L1-L99)
- [bootstrap.yml:1-10](file://beast-gateway/src/main/resources/bootstrap.yml#L1-L10)
- [pom.xml:19-59](file://beast-gateway/pom.xml#L19-L59)

章节来源
- [GatewayApplication.java:1-15](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java#L1-L15)
- [application.yml:1-99](file://beast-gateway/src/main/resources/application.yml#L1-L99)
- [bootstrap.yml:1-10](file://beast-gateway/src/main/resources/bootstrap.yml#L1-L10)
- [pom.xml:19-59](file://beast-gateway/pom.xml#L19-L59)

## 核心组件
- 启动类：启用服务发现能力，作为网关入口。
- 路由与过滤器：通过 application.yml 声明式配置路由规则、前缀剥离与 Sentinel 熔断回退。
- 鉴权过滤器：基于 Sa-Token 的 Reactor 过滤器，统一拦截请求并校验 Token，支持登录/注册等公开接口放行。
- 熔断回退控制器：当下游服务不可用时返回友好提示。
- 依赖与集成：Nacos 服务发现与配置、LoadBalancer 负载均衡、Redis 令牌存储、Sentinel 限流与降级。

章节来源
- [GatewayApplication.java:1-15](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java#L1-L15)
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)
- [application.yml:18-99](file://beast-gateway/src/main/resources/application.yml#L18-L99)
- [pom.xml:19-59](file://beast-gateway/pom.xml#L19-L59)

## 架构总览
网关位于所有业务服务之前，承担以下职责：
- 统一入口与协议适配
- 动态路由与路径重写
- 全局鉴权与访问控制
- 负载均衡与服务发现
- 限流、熔断与降级
- 可观测性与日志

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "beast-gateway"
participant F as "SaTokenReactorFilter"
participant R as "路由匹配器"
participant S as "下游服务(如 beast-auth)"
participant FB as "FallbackController"
C->>G : "HTTP 请求 /api/xxx/**"
G->>F : "进入鉴权过滤器"
alt "白名单路径"
F-->>G : "放行"
else "需要鉴权"
F->>F : "解析 Token/校验有效性"
alt "校验失败"
F-->>C : "未认证响应"
else "校验成功"
G->>R : "匹配路由"
R->>S : "转发请求(带 lb : // 负载均衡)"
S-->>R : "正常响应或异常"
alt "触发熔断/超时/异常"
R->>FB : "调用回退处理器"
FB-->>C : "降级响应"
else "正常"
R-->>C : "透传响应"
end
end
end
```

图表来源
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [application.yml:23-78](file://beast-gateway/src/main/resources/application.yml#L23-L78)
- [FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)

## 详细组件分析

### 路由与负载均衡
- 路由定义：通过 application.yml 中的 routes 列表声明各业务域的路由规则，包含 id、uri、predicates 和 filters。
- 负载均衡：uri 以 lb:// 开头，表示走 LoadBalancer；配合 spring.cloud.gateway.discovery.locator.enabled=true 可实现自动发现与按服务名路由。
- 路径处理：StripPrefix=1 用于去除 /api 前缀，将请求转发到下游服务的实际路径。
- 示例路由：
  - 认证：/api/auth/** -> lb://beast-auth
  - 用户：/api/user/** -> lb://beast-user
  - 班级/学生/学校：/api/class/**,/api/student/**,/api/school/** -> lb://beast-class
  - 宠物：/api/pet/** -> lb://beast-pet
  - 任务：/api/task/** -> lb://beast-task
  - 故事：/api/story/** -> lb://beast-story
  - AI：/api/ai/** -> lb://beast-ai

```mermaid
flowchart TD
Start(["收到请求"]) --> Match["匹配 Path 谓词"]
Match --> Found{"是否命中路由?"}
Found -- "否" --> NotFound["返回 404/默认错误"]
Found -- "是" --> Strip["StripPrefix=1 去除前缀"]
Strip --> LB["LoadBalancer 选择实例"]
LB --> Forward["转发到下游服务"]
Forward --> End(["返回响应"])
```

图表来源
- [application.yml:23-78](file://beast-gateway/src/main/resources/application.yml#L23-L78)

章节来源
- [application.yml:18-78](file://beast-gateway/src/main/resources/application.yml#L18-L78)

### 鉴权过滤器（SaToken）
- 过滤器类型：SaTokenReactorFilter，适用于 WebFlux/Gateway 环境。
- 登录地址：设置登录回调地址，便于未登录时重定向或返回未认证信息。
- 排除路径：对登录、注册、健康检查等公开接口放行，避免重复鉴权。
- 令牌读取：从请求头中读取 Authorization 字段，风格为 UUID，过期时间等参数由 sa-token.* 配置项控制。
- 权限与角色：网关侧仅做“是否已登录”的基础校验；细粒度权限/角色校验在业务服务内实现（例如 auth 服务通过 StpInterface 获取角色）。

```mermaid
classDiagram
class SaTokenFilter {
+getSaTokenReactorFilter() SaTokenReactorFilter
}
class SaTokenReactorFilter {
+setLoginUrl(url) void
+setExcludePathList(paths) void
}
SaTokenFilter --> SaTokenReactorFilter : "创建并配置"
```

图表来源
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [application.yml:85-95](file://beast-gateway/src/main/resources/application.yml#L85-L95)

章节来源
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [application.yml:85-95](file://beast-gateway/src/main/resources/application.yml#L85-L95)
- [SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-45)

### 熔断与降级（Sentinel）
- 集成方式：引入 Sentinel Starter，并在路由级别添加 Sentinel 过滤器，指定 fallbackUri 指向网关内的回退处理器。
- 回退控制器：FallbackController 提供 /fallback/* 端点，返回统一的降级响应体。
- 适用场景：当下游服务不可用、超时或触发限流时，快速返回友好提示，保护网关与上游体验。

```mermaid
sequenceDiagram
participant G as "beast-gateway"
participant SF as "Sentinel 过滤器"
participant FB as "FallbackController"
participant S as "下游服务"
G->>SF : "进入 Sentinel 过滤链"
alt "下游正常"
SF->>S : "转发请求"
S-->>SF : "正常响应"
SF-->>G : "透传响应"
else "触发降级"
SF->>FB : "forward : /fallback/xxx"
FB-->>G : "降级响应"
G-->>Client : "返回 503 友好提示"
end
```

图表来源
- [application.yml:23-42](file://beast-gateway/src/main/resources/application.yml#L23-L42)
- [FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)

章节来源
- [application.yml:23-42](file://beast-gateway/src/main/resources/application.yml#L23-L42)
- [FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)

### 服务发现与配置中心
- 服务发现：Nacos Discovery 配置 server-addr、namespace、group；gateway discovery locator 开启后，可按服务名 lb://service-id 进行路由。
- 配置中心：bootstrap.yml 指定 Nacos Config 的地址、命名空间与分组，支持运行时动态刷新配置（需配合相应刷新注解或监听器）。

章节来源
- [application.yml:8-12](file://beast-gateway/src/main/resources/application.yml#L8-L12)
- [application.yml:18-22](file://beast-gateway/src/main/resources/application.yml#L18-L22)
- [bootstrap.yml:1-10](file://beast-gateway/src/main/resources/bootstrap.yml#L1-L10)

## 依赖关系分析
beast-gateway 的关键依赖包括：
- Spring Cloud Gateway：网关核心
- Nacos Discovery/Config：服务注册与配置管理
- LoadBalancer：客户端负载均衡
- Sentinel：流量治理与熔断降级
- Sa-Token Reactor Starter：网关层鉴权
- Redis：令牌持久化存储

```mermaid
graph LR
GW["beast-gateway"] --> SCG["spring-cloud-starter-gateway"]
GW --> NACDIS["nacos-discovery"]
GW --> NACCFG["nacos-config"]
GW --> LBC["loadbalancer"]
GW --> SEN["sentinel"]
GW --> SAT["sa-token-reactor-spring-boot3-starter"]
GW --> REDIS["spring-boot-starter-data-redis"]
```

图表来源
- [pom.xml:19-59](file://beast-gateway/pom.xml#L19-L59)

章节来源
- [pom.xml:19-59](file://beast-gateway/pom.xml#L19-L59)

## 性能与扩展指南

### 负载均衡策略
- 当前使用 Spring Cloud LoadBalancer，默认策略为轮询。可通过自定义 LoadBalancer 策略或配置项调整行为（例如加权、区域感知等），以满足不同场景需求。
- 建议：
  - 针对热点服务启用连接池与重试策略（结合业务幂等性）。
  - 合理设置下游服务实例数量与健康检查间隔，避免雪崩。

### 熔断与降级最佳实践
- 在关键路由上启用 Sentinel 过滤器，并为每个重要服务配置独立 fallbackUri，确保降级响应语义清晰。
- 在 Sentinel 控制台配置合适的阈值（QPS/线程数/异常比例），并结合业务指标动态调优。
- 建议：
  - 对读多写少的接口优先配置 QPS 限流。
  - 对耗时较长的接口关注 RT 与异常率，及时降级。

### 鉴权与缓存优化
- Sa-Token 使用 Redis 存储令牌，建议：
  - 合理设置 token 过期时间与活动超时，平衡安全与性能。
  - 对高频鉴权路径考虑本地缓存（注意一致性）。
- 建议：
  - 将敏感操作放在业务服务内进行二次校验，网关只做基础鉴权。
  - 对登录/注册等公开接口保持最小化处理逻辑，减少网关压力。

### 自定义过滤器开发
- 在网关中添加自定义 GlobalFilter 或 WebFilter，实现通用横切逻辑（如链路追踪、审计日志、请求签名校验等）。
- 建议：
  - 过滤器尽量无状态，避免阻塞 I/O。
  - 对异常进行统一包装，保证下游错误能正确传播或被捕获。

### 性能优化建议
- 开启 Gateway DEBUG 日志仅在排查阶段使用，生产环境降低日志级别以减少 IO 开销。
- 合理设置 Netty 线程池与缓冲区大小，避免上下文切换过多。
- 对大对象传输启用压缩与分页，减少带宽占用。

[本节为通用指导，不直接分析具体文件]

## 故障排查与监控

### 常见问题定位
- 路由不生效：
  - 检查 predicates 是否正确匹配请求路径。
  - 确认 service-id 已在 Nacos 中注册且命名空间一致。
- 鉴权失败：
  - 核对 Authorization 请求头名称与格式。
  - 确认登录/注册等白名单路径未被误拦截。
- 熔断频繁：
  - 查看 Sentinel 控制台对应资源阈值与实时指标。
  - 检查下游服务健康状态与慢调用情况。

### 监控与可观测性
- 日志：
  - 应用日志：根据业务需要输出关键链路信息。
  - 网关日志：按需开启 org.springframework.cloud.gateway 的 DEBUG 级别用于问题定位。
- 指标：
  - 建议接入 Micrometer + Prometheus + Grafana，采集网关 QPS、延迟、错误率等指标。
  - 结合 Sentinel 控制台观察限流与熔断效果。
- 链路追踪：
  - 建议引入 SkyWalking/Zipkin 等工具，串联网关与下游服务调用链。

章节来源
- [application.yml:97-99](file://beast-gateway/src/main/resources/application.yml#L97-L99)

## 结论
beast-gateway 基于 Spring Cloud Gateway 构建了统一入口，结合 Nacos 实现服务发现与配置管理，使用 Sa-Token 完成网关层统一鉴权，并通过 Sentinel 提供限流与熔断降级能力。通过合理的负载均衡、缓存与监控策略，可在保障系统稳定性的同时提升整体吞吐与用户体验。后续可根据业务演进持续扩展自定义过滤器与治理策略。