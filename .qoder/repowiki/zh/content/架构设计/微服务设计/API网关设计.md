# API网关设计

<cite>
**本文引用的文件**   
- [beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java)
- [beast-gateway/src/main/resources/application.yml](file://beast-gateway/src/main/resources/application.yml)
- [beast-gateway/src/main/resources/bootstrap.yml](file://beast-gateway/src/main/resources/bootstrap.yml)
- [beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
- [beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java)
- [beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
- [beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-auth/src/main/resources/application.yml](file://beast-auth/src/main/resources/application.yml)
- [beast-user/src/main/resources/application.yml](file://beast-user/src/main/resources/application.yml)
- [beast-shop/src/main/resources/application.yml](file://beast-shop/src/main/resources/application.yml)
- [beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java)
- [beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java)
- [beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java)
- [beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClientFallback.java](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClientFallback.java)
</cite>

## 更新摘要
**所做更改**   
- 新增商店服务路由配置，支持商品管理和抽奖功能
- 更新架构图表以包含新的商店服务组件
- 扩展依赖关系分析以反映完整的微服务架构覆盖
- 增强故障排查指南以涵盖商店服务相关问题

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与优化](#性能与优化)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向 CampusBeast 微服务体系的 API 网关，系统性阐述其作为统一入口的职责与设计模式，包括：
- 路由配置、请求转发与负载均衡策略
- SaToken 鉴权过滤器的实现原理（Token 验证、权限检查、用户信息传递）
- 限流熔断与服务降级策略
- 服务发现集成、动态路由配置与监控日志收集方案
- 性能优化技巧与故障排查指南

**更新** 现已完整支持商店服务的商品管理、订单处理和抽奖功能路由。

## 项目结构
网关模块位于 beast-gateway，采用 Spring Cloud Gateway + Nacos + Sentinel + Sa-Token 的组合。关键文件与职责如下：
- 启动类：启用服务发现
- 应用配置：端口、Nacos 注册/发现、Redis、Gateway 路由、Sentinel、Sa-Token、日志级别
- 鉴权过滤器：基于 Sa-Token 的 Reactor 过滤器，定义登录地址与排除路径
- 降级控制器：为受 Sentinel 保护的网关路由提供本地降级响应
- 认证服务：负责登录、签发 Token，并通过 Feign 调用用户服务获取角色信息
- 用户服务：提供用户信息查询接口（被认证服务通过 Feign 调用）
- **新增** 商店服务：提供商品管理、订单处理和抽奖功能

```mermaid
graph TB
subgraph "网关层"
GW["beast-gateway<br/>Spring Cloud Gateway"]
STF["SaTokenReactorFilter<br/>鉴权过滤器"]
FC["FallbackController<br/>网关级降级"]
end
subgraph "认证服务"
AUTH["beast-auth<br/>认证服务"]
SATC["SaTokenConfig<br/>角色/权限加载"]
end
subgraph "业务服务"
USER["beast-user<br/>用户服务"]
CLASSS["beast-class"]
PET["beast-pet"]
TASK["beast-task"]
STORY["beast-story"]
AI["beast-ai"]
SHOP["beast-shop<br/>商店服务"]
end
subgraph "基础设施"
NACOS["Nacos<br/>注册/配置中心"]
REDIS["Redis<br/>Token存储"]
SENTINEL["Sentinel<br/>限流/熔断/降级"]
end
GW --> STF
GW --> FC
GW --> AUTH
GW --> USER
GW --> CLASSS
GW --> PET
GW --> TASK
GW --> STORY
GW --> AI
GW --> SHOP
AUTH --> SATC
AUTH --> USER
GW -.-> NACOS
AUTH -.-> NACOS
USER -.-> NACOS
SHOP -.-> NACOS
GW -.-> REDIS
AUTH -.-> REDIS
GW -.-> SENTINEL
AUTH -.-> SENTINEL
```

**图表来源**
- [beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java:1-15](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java#L1-L15)
- [beast-gateway/src/main/resources/application.yml:1-106](file://beast-gateway/src/main/resources/application.yml#L1-L106)
- [beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)
- [beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [beast-auth/src/main/resources/application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)
- [beast-user/src/main/resources/application.yml:1-50](file://beast-user/src/main/resources/application.yml#L1-L50)
- [beast-shop/src/main/resources/application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-L52)

**章节来源**
- [beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java:1-15](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java#L1-L15)
- [beast-gateway/src/main/resources/application.yml:1-106](file://beast-gateway/src/main/resources/application.yml#L1-L106)
- [beast-gateway/src/main/resources/bootstrap.yml:1-10](file://beast-gateway/src/main/resources/bootstrap.yml#L1-L10)

## 核心组件
- 网关启动与发现
  - 启动类启用服务发现，使网关能够自动发现并路由到各微服务实例。
- 路由与负载均衡
  - 使用 lb:// 前缀将请求转发至对应服务的多个实例，由 LoadBalancer 进行负载均衡。
  - 通过 Path 谓词匹配 /api/* 前缀，并使用 StripPrefix=1 去除一级路径后转发。
  - **新增** 商店服务路由支持 /api/shop/** 和 /api/lottery/** 路径。
- 鉴权过滤器
  - 基于 Sa-Token 的 Reactor 过滤器，在网关层校验 Authorization 头中的 Token，支持登录页与注册页等白名单放行。
- 限流熔断与降级
  - 在网关路由中注入 Sentinel 过滤器，对认证与用户服务路由设置 fallbackUri，触发时返回统一的降级响应。
- 监控与日志
  - 暴露 Actuator 端点，开启 Spring Cloud Gateway 的 DEBUG 日志，便于定位问题。

**章节来源**
- [beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java:1-15](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java#L1-L15)
- [beast-gateway/src/main/resources/application.yml:1-106](file://beast-gateway/src/main/resources/application.yml#L1-L106)
- [beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)

## 架构总览
下图展示了从客户端到网关、再到下游服务与基础设施的整体交互流程，涵盖服务发现、鉴权、路由转发、限流熔断与降级。

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "网关(Gateway)"
participant S as "下游服务(如beast-auth/beast-user/beast-shop)"
participant N as "Nacos"
participant R as "Redis"
participant F as "Sentinel"
C->>G : "HTTP 请求(/api/...)"
G->>N : "解析服务名并拉取实例列表"
N-->>G : "返回实例列表"
G->>G : "SaTokenReactorFilter 校验Token"
alt "鉴权失败或白名单"
G-->>C : "重定向登录或放行"
else "鉴权通过"
G->>F : "进入Sentinel规则校验"
alt "触发限流/熔断"
G->>G : "执行fallbackUri降级"
G-->>C : "返回降级响应"
else "正常"
G->>S : "转发请求(StripPrefix=1)"
S-->>G : "业务响应"
G-->>C : "透传响应"
end
end
Note over G,R : "Sa-Token 使用 Redis 持久化Token"
```

**图表来源**
- [beast-gateway/src/main/resources/application.yml:1-106](file://beast-gateway/src/main/resources/application.yml#L1-L106)
- [beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)

## 详细组件分析

### 网关启动与服务发现
- 启动类启用 @EnableDiscoveryClient，结合 Nacos Discovery 完成服务注册与发现。
- 通过 spring.cloud.gateway.discovery.locator.enabled=true 和 lower-case-service-id=true，自动根据小写服务名生成路由。

**章节来源**
- [beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java:1-15](file://beast-gateway/src/main/java/com/campusbeast/gateway/GatewayApplication.java#L1-L15)
- [beast-gateway/src/main/resources/application.yml:1-106](file://beast-gateway/src/main/resources/application.yml#L1-L106)

### 路由配置与请求转发
- 路由以 id 标识，uri 使用 lb:// 前缀指向具体服务，实现负载均衡。
- predicates 使用 Path=/api/** 匹配，filters 使用 StripPrefix=1 去掉 /api 前缀后转发到下游服务。
- 针对认证与用户服务的路由，额外注入 Sentinel 过滤器并指定 fallbackUri，用于限流熔断时的降级处理。
- **新增** 商店服务路由配置，支持商品管理和抽奖功能的完整覆盖。

**更新** 新增了完整的商店服务路由配置：

```yaml
- id: shop-route
  uri: lb://beast-shop
  predicates:
    - Path=/api/shop/**,/api/lottery/**
  filters:
    - StripPrefix=1
```

**章节来源**
- [beast-gateway/src/main/resources/application.yml:1-106](file://beast-gateway/src/main/resources/application.yml#L1-L106)

### 鉴权过滤器（SaToken）
- 在网关层注册 SaTokenReactorFilter，设置登录地址与排除路径（如登录、注册、Actuator）。
- 所有非白名单请求需携带 Authorization 头中的有效 Token，否则将被拦截并重定向至登录地址。
- Token 风格、超时、并发登录、是否读取 Cookie/Header/Body 等参数在 application.yml 中集中配置。

```mermaid
flowchart TD
Start(["请求进入网关"]) --> CheckPath["判断是否在白名单路径"]
CheckPath --> |是| Pass["直接放行"]
CheckPath --> |否| ValidateToken["校验Authorization头中的Token"]
ValidateToken --> Valid{"Token有效?"}
Valid --> |否| Redirect["重定向到登录地址"]
Valid --> |是| Next["继续后续过滤器/路由转发"]
Redirect --> End(["结束"])
Pass --> End
Next --> End
```

**图表来源**
- [beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [beast-gateway/src/main/resources/application.yml:92-102](file://beast-gateway/src/main/resources/application.yml#L92-L102)

**章节来源**
- [beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [beast-gateway/src/main/resources/application.yml:92-102](file://beast-gateway/src/main/resources/application.yml#L92-L102)

### 认证服务与角色加载
- 认证服务提供登录接口，登录成功后由 Sa-Token 管理会话与 Token。
- 通过实现 StpInterface，在需要权限/角色校验时，按 loginId 查询用户角色并返回给 Sa-Token。
- 角色数据通过 Feign 调用用户服务获取，若调用失败则记录异常并返回空集合。

```mermaid
classDiagram
class SaTokenConfig {
+getPermissionList(loginId, loginType) String[]
+getRoleList(loginId, loginType) String[]
-userFeignClient : UserFeignClient
}
class UserFeignClient {
+getUserById(id) R~Object~
+getUserByUsername(username) R~Object~
+register(request) R~Object~
}
SaTokenConfig --> UserFeignClient : "通过Feign获取用户角色"
```

**图表来源**
- [beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

**章节来源**
- [beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

### 限流熔断与服务降级
- 网关路由中注入 Sentinel 过滤器，并为认证与用户服务路由配置 fallbackUri。
- 当触发限流或熔断时，网关将转发到 FallbackController 的对应降级接口，返回统一错误码与提示。
- 认证服务内部也集成了 Sentinel，可进一步保护其自身接口。

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "网关"
participant S as "下游服务"
participant F as "Sentinel"
participant FC as "FallbackController"
C->>G : "请求/api/auth/**"
G->>F : "进入Sentinel规则"
alt "触发限流/熔断"
G->>FC : "forward : /fallback/auth"
FC-->>C : "返回503降级响应"
else "未触发"
G->>S : "转发请求"
S-->>G : "业务响应"
G-->>C : "透传响应"
end
```

**图表来源**
- [beast-gateway/src/main/resources/application.yml:24-42](file://beast-gateway/src/main/resources/application.yml#L24-L42)
- [beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)
- [beast-auth/src/main/resources/application.yml:46-50](file://beast-auth/src/main/resources/application.yml#L46-L50)

**章节来源**
- [beast-gateway/src/main/resources/application.yml:24-42](file://beast-gateway/src/main/resources/application.yml#L24-L42)
- [beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)
- [beast-auth/src/main/resources/application.yml:46-50](file://beast-auth/src/main/resources/application.yml#L46-L50)

### 服务发现集成与动态路由
- 通过 Nacos Discovery 完成服务注册与发现，网关自动维护服务实例列表。
- 使用 discovery.locator.enabled=true 与 lower-case-service-id=true，简化路由配置。
- bootstrap.yml 配置 Nacos Config，便于后续扩展动态配置能力（当前路由已内嵌于 application.yml）。

**章节来源**
- [beast-gateway/src/main/resources/application.yml:8-22](file://beast-gateway/src/main/resources/application.yml#L8-L22)
- [beast-gateway/src/main/resources/bootstrap.yml:1-10](file://beast-gateway/src/main/resources/bootstrap.yml#L1-L10)

### 监控与日志收集
- 暴露 Actuator 端点，包含健康检查等指标，便于外部监控系统采集。
- 开启 Spring Cloud Gateway 的 DEBUG 日志，有助于定位路由与过滤器问题。
- 建议在生产环境调整日志级别，并结合日志聚合平台进行统一收集与分析。

**章节来源**
- [beast-gateway/src/main/resources/application.yml:104-106](file://beast-gateway/src/main/resources/application.yml#L104-L106)
- [beast-auth/src/main/resources/application.yml:52-63](file://beast-auth/src/main/resources/application.yml#L52-L63)
- [beast-user/src/main/resources/application.yml:39-50](file://beast-user/src/main/resources/application.yml#L39-L50)
- [beast-shop/src/main/resources/application.yml:40-52](file://beast-shop/src/main/resources/application.yml#L40-L52)

### 商店服务功能详解
**新增** 商店服务提供了完整的电商功能，包括商品管理、订单处理和抽奖系统：

#### 商品管理功能
- 商品列表查询：按班级ID获取可用商品
- 商品详情：获取单个商品信息
- 商品CRUD：创建、更新、删除商品
- 购买功能：处理学生购买商品的业务逻辑

#### 抽奖系统功能
- 抽奖配置管理：创建、更新抽奖活动配置
- 抽奖参与：学生参与抽奖活动
- 抽奖记录：查询学生的抽奖历史记录

#### 技术特性
- 使用 MyBatis-Plus 进行数据访问
- 集成 Redis 缓存提升性能
- 支持事务保证数据一致性
- 完善的异常处理和业务验证

**章节来源**
- [beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java:1-135](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L1-135)
- [beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java:1-116](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L1-116)
- [beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java:1-97](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java#L1-97)
- [beast-shop/src/main/resources/application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-52)

## 依赖关系分析
网关与认证、用户及其他业务服务之间的依赖关系如下：

```mermaid
graph LR
GW["beast-gateway"] --> AUTH["beast-auth"]
GW --> USER["beast-user"]
GW --> CLASSS["beast-class"]
GW --> PET["beast-pet"]
GW --> TASK["beast-task"]
GW --> STORY["beast-story"]
GW --> AI["beast-ai"]
GW --> SHOP["beast-shop"]
AUTH --> USER
AUTH -.-> FEIGN["UserFeignClient"]
FEIGN --> USER
```

**更新** 新增了商店服务的依赖关系，实现了完整的微服务架构覆盖。

**图表来源**
- [beast-gateway/src/main/resources/application.yml:24-84](file://beast-gateway/src/main/resources/application.yml#L24-L84)
- [beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

**章节来源**
- [beast-gateway/src/main/resources/application.yml:24-84](file://beast-gateway/src/main/resources/application.yml#L24-L84)
- [beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

## 性能与优化
- 连接与线程模型
  - 网关基于 Reactor 非阻塞模型，合理设置线程池与连接池参数，避免阻塞操作影响吞吐。
- 缓存与去重
  - 对于热点读接口，可在网关层增加缓存策略（如基于 Redis），减少下游压力。
  - **新增** 商店服务的商品列表和抽奖配置可使用缓存优化。
- 负载均衡策略
  - 默认轮询策略适用于大多数场景；如需按权重或区域分发，可自定义 LoadBalancer 规则。
- 限流粒度
  - 结合 Sentinel 的 QPS/线程数/响应时间等多维度指标，对不同路由设置差异化阈值。
  - **建议** 为商店服务的购买和抽奖接口设置更严格的限流策略。
- 降级与快速失败
  - 为关键路由配置合理的 fallbackUri，确保在异常情况下快速返回友好提示，避免雪崩。
- 日志与追踪
  - 生产环境降低日志级别，结合链路追踪（如 SkyWalking、Zipkin）提升可观测性。

## 故障排查指南
- 鉴权失败
  - 检查 Authorization 头是否正确携带，确认 Sa-Token 的 token-name、is-read-header 等配置一致。
  - 核对白名单路径是否包含登录与注册接口，避免循环重定向。
- 路由无法转发
  - 确认 Nacos 中服务已注册且命名空间/分组正确。
  - 检查 gateway.routes 的 predicates 与 filters 配置，尤其是 StripPrefix 与 lb:// 前缀。
  - **新增** 检查商店服务路由配置是否正确：/api/shop/** 和 /api/lottery/**。
- 限流/熔断触发
  - 查看 Sentinel 控制台规则，确认阈值是否过低。
  - 检查 fallbackUri 映射的控制器是否存在并可访问。
- 用户服务不可用
  - 观察 Feign 的 fallback 是否生效，确认用户服务健康状态与数据库连接。
- **新增** 商店服务问题排查
  - 检查商品库存扣减逻辑是否正确处理并发情况
  - 验证抽奖活动的奖品配置和时间范围设置
  - 确认订单状态流转是否符合业务预期
  - 检查数据库连接和事务执行情况
- 日志与监控
  - 临时提升网关与相关服务的日志级别，定位问题根因。
  - 使用 Actuator 的健康检查与指标端点评估系统状态。

**章节来源**
- [beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [beast-gateway/src/main/resources/application.yml:92-106](file://beast-gateway/src/main/resources/application.yml#L92-L106)
- [beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java:1-36](file://beast-gateway/src/main/java/com/campusbeast/gateway/controller/FallbackController.java#L1-L36)
- [beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClientFallback.java:1-26](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClientFallback.java#L1-L26)
- [beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java:37-78](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java#L37-L78)

## 结论
CampusBeast 网关以 Spring Cloud Gateway 为核心，结合 Nacos 服务发现、Sentinel 限流熔断与 Sa-Token 鉴权，构建了统一、安全、可扩展的入口层。通过清晰的路由与过滤器链、完善的降级策略与监控日志体系，能够有效支撑多业务域的微服务协同与高可用运行。

**更新** 现已完整支持商店服务的商品管理、订单处理和抽奖功能，实现了微服务架构的完整覆盖。后续可在动态配置、灰度发布、全链路追踪等方面持续演进。

## 附录
- 关键配置项说明
  - 网关端口与名称：server.port、spring.application.name
  - Nacos 注册/发现：server-addr、namespace、group
  - 路由与转发：routes.id/uri/predicates/filters
  - Sentinel：transport.dashboard/port、web-context-unify
  - Sa-Token：token-name/token-style/is-read-header/timeout 等
  - 日志级别：org.springframework.cloud.gateway 的日志等级
  - **新增** 商店服务配置：端口8087、数据库连接、Redis配置

**章节来源**
- [beast-gateway/src/main/resources/application.yml:1-106](file://beast-gateway/src/main/resources/application.yml#L1-L106)
- [beast-auth/src/main/resources/application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)
- [beast-user/src/main/resources/application.yml:1-50](file://beast-user/src/main/resources/application.yml#L1-L50)
- [beast-shop/src/main/resources/application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-52)