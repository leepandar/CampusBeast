# AI服务设计

<cite>
**本文引用的文件**
- [AiConfig.java](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java)
- [application.yml](file://beast-ai/src/main/resources/application.yml)
- [AiService.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java)
- [AiServiceImpl.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java)
- [AiController.java](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [AiFeignClientFallback.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与高可用](#性能与高可用)
8. [监控、成本与优化](#监控成本与优化)
9. [故障排查指南](#故障排查指南)
10. [结论](#结论)

## 简介
本文件面向 CampusBeast 的 AI 服务，围绕大语言模型接口集成、内容生成引擎与图像生成功能，系统化阐述配置管理、业务封装、调用链路、错误处理与高可用策略。文档同时给出可落地的部署、限流、降级、重试与监控建议，帮助读者在现有代码基础上快速扩展与运维。

## 项目结构
AI 能力集中在 beast-ai 模块，对外暴露 REST 接口；其他微服务通过 Feign 客户端访问。通用响应体 R 定义于 beast-common。

```mermaid
graph TB
subgraph "beast-ai"
C["AiController<br/>REST 控制器"]
S["AiService / AiServiceImpl<br/>业务实现"]
CFG["AiConfig<br/>配置类"]
APPYML["application.yml<br/>应用配置"]
end
subgraph "beast-common"
FEIGN["AiFeignClient<br/>Feign 客户端"]
FALLBACK["AiFeignClientFallback<br/>熔断降级"]
RESP["R<T><br/>统一响应体"]
end
C --> S
S --> CFG
C --> RESP
FEIGN --> C
FEIGN --> FALLBACK
APPYML --> CFG
```

图表来源
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [AiService.java:1-9](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L1-L9)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

章节来源
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [AiService.java:1-9](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L1-L9)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

## 核心组件
- 配置层：AiConfig 提供第三方 AI 服务的连接参数（API Key、URL、模型、最大 Token、温度等），由 application.yml 注入。
- 控制层：AiController 暴露“故事生成”和“图片生成”两个 POST 接口，接收并校验请求，返回统一响应体 R。
- 服务层：AiService 定义能力契约；AiServiceImpl 使用 RestTemplate 调用外部 LLM 文本接口，并提供图片生成的占位实现与兜底逻辑。
- 远程调用：AiFeignClient 为其他微服务提供 Feign 客户端，配合 AiFeignClientFallback 实现服务不可用时的降级。
- 统一响应：R 提供 success/error 等便捷方法，贯穿各层。

章节来源
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [application.yml:14-19](file://beast-ai/src/main/resources/application.yml#L14-L19)
- [AiController.java:23-33](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L33)
- [AiService.java:3-8](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L3-L8)
- [AiServiceImpl.java:24-49](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L24-L49)
- [AiFeignClient.java:10-18](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L10-L18)
- [AiFeignClientFallback.java:11-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L11-L19)
- [R.java:24-58](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L24-L58)

## 架构总览
从调用方到外部 AI 服务的端到端流程如下：

```mermaid
sequenceDiagram
participant Client as "调用方服务"
participant Gateway as "网关(可选)"
participant Feign as "AiFeignClient"
participant Ctrl as "AiController"
participant Svc as "AiServiceImpl"
participant HTTP as "RestTemplate"
participant LLM as "外部LLM API"
Client->>Gateway : "HTTP 请求"
Gateway-->>Feign : "转发至 beast-ai"
Feign->>Ctrl : "POST /ai/generate-story"
Ctrl->>Svc : "generateStoryResponse(prompt)"
Svc->>HTTP : "POST 外部文本生成接口"
HTTP->>LLM : "携带 model/prompt/max_tokens/temperature"
LLM-->>HTTP : "返回文本结果"
HTTP-->>Svc : "响应体字符串"
Svc-->>Ctrl : "提取后的内容或兜底文案"
Ctrl-->>Client : "R.success(data)"
```

图表来源
- [AiFeignClient.java:10-18](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L10-L18)
- [AiController.java:23-27](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L27)
- [AiServiceImpl.java:24-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L24-L39)
- [application.yml:14-19](file://beast-ai/src/main/resources/application.yml#L14-L19)

## 详细组件分析

### 配置管理：AiConfig 与 application.yml
- AiConfig 通过 @ConfigurationProperties(prefix = "ai") 绑定 ai.* 配置项，包括 apiKey、apiUrl、model、maxTokens、temperature。
- application.yml 中已提供默认值，便于本地调试与生产替换。
- 建议补充：
  - 认证机制：apiKey 作为请求头或鉴权参数传递（当前未在实现中体现）。
  - 限流策略：结合 Sentinel 配置（已在 application.yml 中启用）进行 QPS/并发限制。
  - 多模型路由：按场景选择不同 model 与 temperature。

章节来源
- [AiConfig.java:7-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L7-L22)
- [application.yml:14-19](file://beast-ai/src/main/resources/application.yml#L14-L19)
- [application.yml:21-25](file://beast-ai/src/main/resources/application.yml#L21-L25)

### 服务层：AiService 与 AiServiceImpl
- 接口定义：
  - generateStoryResponse(prompt)：文本生成。
  - generateImage(prompt)：图片生成（当前为占位实现）。
- 文本生成流程：
  - 组装请求体：model、prompt、max_tokens、temperature。
  - 通过 RestTemplate.postForObject 调用外部 LLM 接口。
  - 异常捕获后记录日志并返回兜底文案。
- 图片生成流程：
  - 当前直接返回示例 URL，异常时返回默认图片地址。
- 可扩展点：
  - 增加重试与退避策略。
  - 接入真实图片生成 API。
  - 对响应体进行结构化解析与校验。

```mermaid
flowchart TD
Start(["进入 generateStoryResponse"]) --> BuildReq["构建请求体<br/>model/prompt/max_tokens/temperature"]
BuildReq --> CallLLM["RestTemplate 调用外部接口"]
CallLLM --> Ok{"调用成功?"}
Ok --> |是| Extract["提取内容"]
Ok --> |否| Fallback["记录日志并返回兜底文案"]
Extract --> End(["返回结果"])
Fallback --> End
```

图表来源
- [AiServiceImpl.java:24-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L24-L39)
- [AiServiceImpl.java:51-60](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L51-L60)

章节来源
- [AiService.java:3-8](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L3-L8)
- [AiServiceImpl.java:12-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L12-L62)

### 控制层：AiController
- 暴露两个 POST 接口：
  - /ai/generate-story：接收 prompt，调用服务层生成故事文本。
  - /ai/generate-image：接收 prompt，调用服务层生成图片链接。
- 使用 Bean Validation 校验必填字段，统一通过 R 返回。

```mermaid
classDiagram
class AiController {
+generateStory(request) R<String>
+generateImage(request) R<String>
}
class AiService {
<<interface>>
+generateStoryResponse(prompt) String
+generateImage(prompt) String
}
class R~T~ {
+success(data) R<T>
+error(code, message) R<T>
}
AiController --> AiService : "调用"
AiController --> R~T~ : "返回"
```

图表来源
- [AiController.java:23-33](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L33)
- [AiService.java:3-8](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L3-L8)
- [R.java:24-58](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L24-L58)

章节来源
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

### 远程调用与降级：AiFeignClient 与 AiFeignClientFallback
- AiFeignClient 声明了与 AiController 一致的接口映射，供其他服务远程调用。
- AiFeignClientFallback 在服务不可用时返回统一的 503 错误码与提示，保障系统整体可用性。

```mermaid
sequenceDiagram
participant Caller as "调用方服务"
participant Feign as "AiFeignClient"
participant Fallback as "AiFeignClientFallback"
participant AI as "beast-ai"
Caller->>Feign : "generateStory(Map)"
alt "AI服务正常"
Feign->>AI : "POST /ai/generate-story"
AI-->>Feign : "R.success(data)"
Feign-->>Caller : "R.success(data)"
else "AI服务异常"
Feign->>Fallback : "触发降级"
Fallback-->>Caller : "R.error(503, 'AI服务暂时不可用')"
end
```

图表来源
- [AiFeignClient.java:10-18](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L10-L18)
- [AiFeignClientFallback.java:11-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L11-L19)

章节来源
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-22)

## 依赖关系分析
- 控制层依赖服务层，服务层依赖配置与 HTTP 客户端。
- 跨服务通过 Feign 解耦，配合 Fallback 提升韧性。
- 统一响应体 R 贯穿全链路，简化上层消费。

```mermaid
graph LR
Feign["AiFeignClient"] --> Ctrl["AiController"]
Ctrl --> Svc["AiServiceImpl"]
Svc --> CFG["AiConfig"]
Svc --> RT["RestTemplate"]
Ctrl --> Resp["R<T>"]
```

图表来源
- [AiFeignClient.java:10-18](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L10-L18)
- [AiController.java:23-33](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L33)
- [AiServiceImpl.java:16-22](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L16-L22)
- [AiConfig.java:7-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L7-L22)
- [R.java:24-58](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L24-L58)

章节来源
- [AiServiceImpl.java:16-22](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L16-L22)
- [AiConfig.java:7-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L7-L22)
- [R.java:24-58](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L24-L58)

## 性能与高可用
- 负载均衡与注册发现
  - 服务名：beast-ai，注册中心 Nacos（见 application.yml）。
  - 建议：开启多实例部署，结合 Spring Cloud LoadBalancer 自动均衡。
- 限流与熔断
  - Sentinel 已启用（transport/dashboard/port/web-context-unify），可在控制台配置规则。
  - 建议在 AiServiceImpl 入口或 Controller 层对热点接口设置 QPS/线程数阈值。
- 重试与退避
  - 当前未实现重试。建议对幂等性良好的读类操作增加指数退避重试（如网络抖动、临时 5xx）。
- 降级策略
  - 文本生成：内部兜底文案（见 AiServiceImpl 的 fallback 方法）。
  - 图片生成：返回默认图片地址。
  - 跨服务：AiFeignClientFallback 返回 503。
- 超时与连接池
  - 建议为 RestTemplate 配置合理的 connectTimeout/readTimeout，避免长尾阻塞。
- 弹性伸缩
  - 基于 CPU/内存/QPS 指标进行水平扩容，结合容器编排平台滚动更新。

章节来源
- [application.yml:7-12](file://beast-ai/src/main/resources/application.yml#L7-L12)
- [application.yml:21-25](file://beast-ai/src/main/resources/application.yml#L21-L25)
- [AiServiceImpl.java:35-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L35-L39)
- [AiServiceImpl.java:42-49](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L42-L49)
- [AiFeignClientFallback.java:11-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L11-L19)

## 监控、成本与优化
- 监控与健康检查
  - management.endpoints.web.exposure.include 已包含全部端点，health.show-details=always，便于健康探测与告警。
  - 建议：采集关键指标（QPS、P95/P99 延迟、错误率、外部 API 耗时、Token 用量）。
- 成本控制
  - 通过 maxTokens 与 temperature 控制输出长度与创造性，降低不必要消耗。
  - 引入缓存：相同 prompt 命中缓存，减少重复调用。
  - 配额与预算：结合外部 API 账单与 Sentinel 限流，防止超支。
- 性能优化
  - 异步化：对非实时任务采用消息队列异步处理。
  - 批处理：合并相似请求，减少上下文切换。
  - 连接复用：复用 RestTemplate 实例，合理配置连接池。
  - 压缩与序列化：根据外部 API 支持情况选择合适格式。

章节来源
- [application.yml:27-34](file://beast-ai/src/main/resources/application.yml#L27-L34)
- [application.yml:14-19](file://beast-ai/src/main/resources/application.yml#L14-L19)

## 故障排查指南
- 常见问题定位
  - 外部 API 不可达：检查 apiUrl、apiKey、网络连通性与证书。
  - 参数不合法：确认 prompt 非空、maxTokens/temperature 范围合理。
  - 服务降级：观察 Feign Fallback 是否被触发，检查 Nacos 注册状态。
  - 限流触发：查看 Sentinel 控制台规则与实时指标。
- 日志与追踪
  - 日志级别已设置为 DEBUG，关注 AiServiceImpl 中的错误日志。
  - 建议：为每次请求添加 traceId，串联网关、Feign、服务与外部 API 调用链。
- 恢复策略
  - 临时降级：优先返回兜底文案/默认图，保障用户体验。
  - 快速回滚：配置热更新或灰度发布，快速切回稳定版本。
  - 熔断隔离：对不稳定上游进行熔断，避免雪崩。

章节来源
- [AiServiceImpl.java:35-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L35-L39)
- [AiServiceImpl.java:42-49](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L42-L49)
- [AiFeignClientFallback.java:11-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L11-L19)
- [application.yml:36-38](file://beast-ai/src/main/resources/application.yml#L36-L38)

## 结论
当前 AI 服务已具备基础的文本与图片生成能力，并通过 Feign 与 Fallback 实现了跨服务调用的基本韧性。下一步建议完善认证、重试、监控与成本治理，结合 Sentinel 精细化限流与灰度发布，持续提升稳定性与性价比。