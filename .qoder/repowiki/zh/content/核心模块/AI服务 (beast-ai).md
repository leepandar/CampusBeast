# AI服务 (beast-ai)

<cite>
**本文引用的文件**
- [AiApplication.java](file://beast-ai/src/main/java/com/campusbeast/ai/AiApplication.java)
- [AiConfig.java](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java)
- [AiController.java](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java)
- [AiService.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java)
- [AiServiceImpl.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java)
- [application.yml](file://beast-ai/src/main/resources/application.yml)
- [pom.xml](file://beast-ai/pom.xml)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [AiFeignClientFallback.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
</cite>

## 更新摘要
**所做更改**
- 新增完整的AiController控制器，提供故事和图片生成HTTP接口
- 实现Feign客户端集成，支持微服务间声明式调用
- 完善错误处理和降级机制，确保服务高可用性
- 增强服务层实现，包含第三方AI平台集成逻辑
- 优化配置管理和参数校验机制

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可用性](#性能与可用性)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：API使用示例与调用频率控制](#附录api使用示例与调用频率控制)

## 简介
本模块为 CampusBeast 的 AI 能力中心，提供统一的智能对话与内容生成入口，包括故事文本生成与图像生成接口。服务基于 Spring Boot + Spring Cloud Alibaba（Nacos、Sentinel）构建，通过 RestTemplate 调用第三方 AI 平台 API，并以 Feign 客户端暴露给其他微服务消费。当前版本已实现完整的控制器层、服务层、配置管理、错误处理与降级机制，具备生产环境可用的基础能力，便于后续扩展上下文管理、安全过滤、质量评估与限流熔断等高级功能。

## 项目结构
AI 模块采用分层组织方式：启动类、配置、控制器、服务接口与实现、资源配置文件，以及公共响应体与异常处理由通用模块提供。

```mermaid
graph TB
subgraph "beast-ai"
A["AiApplication<br/>应用启动"] --> B["AiController<br/>HTTP 接口"]
B --> C["AiService<br/>服务接口"]
C --> D["AiServiceImpl<br/>服务实现"]
D --> E["AiConfig<br/>AI 配置"]
D --> F["RestTemplate<br/>HTTP 客户端"]
G["application.yml<br/>端口/Nacos/Sentinel/AI参数"] -.-> D
H["pom.xml<br/>依赖声明"] -.-> A
end
subgraph "beast-common"
I["R.java<br/>统一响应体"] -.-> B
J["AiFeignClient.java<br/>Feign 客户端"] -.-> B
K["AiFeignClientFallback.java<br/>Feign 降级"] -.-> J
L["BusinessException.java<br/>业务异常"] -.-> B
M["GlobalExceptionHandler.java<br/>全局异常处理"] -.-> B
end
```

**图示来源**
- [AiApplication.java:1-15](file://beast-ai/src/main/java/com/campusbeast/ai/AiApplication.java#L1-L15)
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [AiService.java:1-9](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L1-L9)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)
- [pom.xml:1-54](file://beast-ai/pom.xml#L1-L54)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)

**章节来源**
- [AiApplication.java:1-15](file://beast-ai/src/main/java/com/campusbeast/ai/AiApplication.java#L1-L15)
- [pom.xml:1-54](file://beast-ai/pom.xml#L1-L54)

## 核心组件
- **应用启动器**：启用服务发现，注册到 Nacos。
- **配置类**：从配置中心或本地 application.yml 加载第三方 AI 平台的密钥、端点、模型与生成参数。
- **控制器层**：对外暴露 /ai/generate-story 与 /ai/generate-image 两个 HTTP 接口，接收 prompt 并返回统一响应体，包含完整的数据校验。
- **服务接口与实现**：封装对第三方 AI 服务的调用逻辑，包含请求组装、响应解析、异常捕获与降级返回。
- **Feign客户端**：供其他微服务以声明式方式调用 AI 服务，并提供失败降级策略。
- **统一响应体与异常处理**：跨模块复用 R 响应结构与全局异常处理器，保证一致的错误码与消息格式。

**章节来源**
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [AiService.java:1-9](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L1-L9)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)

## 架构总览
AI 服务作为独立微服务运行在指定端口，通过 Nacos 完成服务注册与发现；外部消费者通过网关或直接 Feign 调用访问。服务内部通过 RestTemplate 向第三方 AI 平台发起 HTTP 请求，并将结果标准化后返回。

```mermaid
graph TB
Client["调用方服务/前端"] --> Gateway["API 网关(可选)"]
Gateway --> Feign["AiFeignClient<br/>声明式调用"]
Feign --> Controller["AiController<br/>/ai/*"]
Controller --> Service["AiServiceImpl<br/>业务编排"]
Service --> Config["AiConfig<br/>AI 平台参数"]
Service --> HTTP["RestTemplate<br/>HTTP 客户端"]
HTTP --> ThirdParty["第三方 AI 平台 API"]
Service --> Fallback["降级策略<br/>默认文案/图片"]
```

**图示来源**
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)

## 详细组件分析

### 控制器层：AI 接口定义与入参校验
**更新** 新增完整的控制器实现，包含数据校验和统一响应处理

- **路径与职责**
  - POST /ai/generate-story：接收 prompt，委托服务层生成故事文本。
  - POST /ai/generate-image：接收 prompt，委托服务层生成图片链接。
- **入参校验**
  - 使用 @Validated 与 @NotBlank 注解进行非空校验，不合法时由全局异常处理器返回 400 错误。
  - 定义独立的请求对象 GenerateStoryRequest 和 GenerateImageRequest，提高代码可读性。
- **返回值**
  - 统一包装为 R<T>，成功时 code=200，data 为生成的文本或图片 URL。

```mermaid
sequenceDiagram
participant C as "调用方"
participant Ctrl as "AiController"
participant Svc as "AiServiceImpl"
participant CFG as "AiConfig"
participant RT as "RestTemplate"
participant TP as "第三方AI平台"
C->>Ctrl : POST /ai/generate-story {prompt}
Ctrl->>Ctrl : 参数校验 (@Validated)
Ctrl->>Svc : generateStoryResponse(prompt)
Svc->>CFG : 读取 model/max_tokens/temperature
Svc->>RT : POST ai.apiUrl 请求体{model,prompt,max_tokens,temperature}
RT-->>Svc : 第三方响应字符串
Svc->>Svc : extractContent()
Svc-->>Ctrl : 文本内容
Ctrl-->>C : R.success(文本)
```

**图示来源**
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)

**章节来源**
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)

### 服务层：第三方 AI 集成与降级
**更新** 完善的服务实现，包含完整的异常处理和降级机制

- **故事生成流程**
  - 组装请求体：包含模型名称、提示词、最大 token 数与温度参数。
  - 发送 HTTP 请求：通过 RestTemplate.postForObject 调用配置的第三方 API 地址。
  - 解析响应：当前实现直接透传响应字符串，可在此处增加 JSON 解析与字段提取。
  - 异常处理：捕获异常并记录日志，返回预设的降级文案。
- **图片生成流程**
  - 当前为占位实现，返回固定图片 URL；可在后续接入真实图像生成 API。
  - 包含完整的异常处理，确保服务稳定性。
- **降级策略**
  - 当第三方服务不可用或超时，返回友好的默认文案或默认图片，保障用户体验。
  - 降级文案包含神兽主题元素，提升用户感知。

```mermaid
flowchart TD
Start(["进入 generateStoryResponse"]) --> BuildReq["组装请求体<br/>model/prompt/max_tokens/temperature"]
BuildReq --> CallAPI["RestTemplate 调用第三方 API"]
CallAPI --> RespOK{"是否成功?"}
RespOK --> |是| Extract["extractContent 解析响应"]
RespOK --> |否| Fallback["generateFallbackResponse 返回降级文案"]
Extract --> Return["返回文本"]
Fallback --> Return
```

**图示来源**
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)

**章节来源**
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)

### 配置管理：AI 平台参数与环境隔离
- **配置项**
  - api-key：第三方平台鉴权密钥。
  - api-url：第三方平台 API 地址。
  - model：使用的模型名称。
  - max-tokens：单次生成最大 token 数。
  - temperature：生成随机性控制。
- **配置来源**
  - 本地 application.yml 中 ai.* 前缀的配置。
  - 结合 Nacos 配置中心可实现动态刷新与多环境隔离。
- **运行时注入**
  - AiConfig 通过 @ConfigurationProperties(prefix = "ai") 绑定配置，被服务实现注入使用。

**章节来源**
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)

### 服务发现与远程调用
**更新** 新增完整的Feign客户端集成和降级机制

- **服务注册**
  - 启动类启用服务发现，将自身注册至 Nacos。
- **远程调用**
  - 其他服务通过 AiFeignClient 声明式调用 AI 服务接口。
  - 当 AI 服务不可用时，AiFeignClientFallback 返回 503 错误码与友好提示。
- **降级策略**
  - Feign客户端配置了fallback类，确保上游服务在AI服务不可用时仍能获得明确的错误响应。

```mermaid
classDiagram
class AiFeignClient {
+generateStory(request) R~String~
+generateImage(request) R~String~
}
class AiFeignClientFallback {
+generateStory(request) R~String~
+generateImage(request) R~String~
}
class AiController {
+generateStory(request) R~String~
+generateImage(request) R~String~
}
AiFeignClient <|.. AiFeignClientFallback : "fallback"
AiController --> AiFeignClient : "被其他服务调用"
```

**图示来源**
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)

**章节来源**
- [AiApplication.java:1-15](file://beast-ai/src/main/java/com/campusbeast/ai/AiApplication.java#L1-L15)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)

### 统一响应与异常处理
- **统一响应体 R<T>**
  - 包含 code、message、data、timestamp，提供 success/error/unauthorized/forbidden/notFound/badRequest 便捷方法。
- **全局异常处理**
  - 业务异常 BusinessException：按自定义 code 与 message 返回。
  - 参数校验异常 MethodArgumentNotValidException：拼接字段错误信息，返回 400。
  - 非法参数 IllegalArgumentException：返回 400。
  - 未捕获异常 Exception：返回 500 系统内部错误。

**章节来源**
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)

## 依赖关系分析
- **模块内依赖**
  - beast-ai 依赖 beast-common（统一响应、Feign 客户端、异常）。
  - 引入 Spring Cloud Alibaba（Nacos 注册与配置、Sentinel 限流熔断）、Web、Validation、Actuator、Prometheus 指标采集。
- **外部依赖**
  - 第三方 AI 平台 API（通过 RestTemplate 调用）。
  - Nacos 服务注册与配置中心。
  - Sentinel 控制台用于监控与规则下发。

```mermaid
graph LR
Common["beast-common"] --> AI["beast-ai"]
AI --> Nacos["Nacos 注册/配置"]
AI --> Sentinel["Sentinel 限流/熔断"]
AI --> Web["Spring Web/Validation/Actuator"]
AI --> ThirdParty["第三方 AI 平台 API"]
```

**图示来源**
- [pom.xml:1-54](file://beast-ai/pom.xml#L1-L54)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)

**章节来源**
- [pom.xml:1-54](file://beast-ai/pom.xml#L1-L54)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)

## 性能与可用性
- **连接与超时**
  - 当前使用默认 RestTemplate，建议在生产环境配置连接池、读写超时与重试策略，避免长尾延迟影响整体吞吐。
- **并发与线程**
  - 在高并发场景下，建议为 RestTemplate 配置合适的线程池与连接池大小，并结合 Sentinel 进行流量整形。
- **降级与容错**
  - 服务层已实现基础降级（返回默认文案/图片），Feign 层也提供 fallback，确保上游服务在 AI 不可用时仍可稳定返回。
  - 控制器层包含完整的数据校验，防止无效请求进入服务层。
- **可观测性**
  - Actuator 暴露健康检查与端点，Prometheus 指标可用于监控 QPS、延迟与错误率。

## 故障排查指南
- **常见问题定位**
  - 第三方 API 不可达：检查 ai.api-url、网络连通性与鉴权密钥 ai.api-key。
  - 参数校验失败：确认请求体 prompt 非空，查看全局异常处理返回的 400 消息。
  - 服务不可用：观察 Feign 降级返回的 503 错误，检查 Nacos 服务状态与 Sentinel 规则。
- **日志与诊断**
  - 服务层异常日志包含错误原因，便于快速定位问题。
  - 可通过 Actuator 健康检查与 Prometheus 指标评估服务状态。

**章节来源**
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)

## 结论
beast-ai 模块提供了简洁可靠的 AI 能力接入层，涵盖故事文本与图像生成两类典型场景。当前版本已实现完整的控制器层、服务层、配置管理、错误处理与降级机制，具备生产环境可用的基础能力。Feign客户端的集成使得其他微服务可以方便地调用AI服务，而完善的异常处理确保了系统的稳定性。后续可在该基础上增强上下文管理、安全过滤、质量评估、限流熔断与可观测性，以满足更复杂的校园 AI 应用场景。

## 附录：API使用示例与调用频率控制

### 接口清单
- **故事生成**
  - 方法：POST
  - 路径：/ai/generate-story
  - 请求体：{ "prompt": "用户输入的故事主题或提示词" }
  - 响应：R<String>，data 为生成的故事文本
- **图片生成**
  - 方法：POST
  - 路径：/ai/generate-image
  - 请求体：{ "prompt": "用户输入的图片描述" }
  - 响应：R<String>，data 为图片 URL

**章节来源**
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

### 调用频率控制与熔断
- **本地限流**
  - 当前未在服务层实现令牌桶或滑动窗口限流，建议在网关层或 Sentinel 中配置针对 /ai/* 的路径级限流规则。
- **熔断与降级**
  - 服务层已实现基础降级（返回默认文案/图片）。
  - Feign 客户端已配置 fallback，当 AI 服务不可用时返回 503。
- **监控与告警**
  - 通过 Actuator 与 Prometheus 收集指标，结合 Sentinel 控制台设置阈值与告警。

**章节来源**
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [AiFeignClientFallback.java:1-22](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L1-L22)
- [application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)

### 安全过滤与质量评估（规划）
- **安全过滤**
  - 建议在服务层增加输入输出过滤，拦截敏感词与违规内容，必要时接入内容审核服务。
- **质量评估**
  - 可对生成文本进行可读性、连贯性与相关性评分，对图片进行清晰度与合规性检测，提升内容质量。
- **上下文管理（规划）**
  - 在多轮对话场景中，建议引入会话存储（如 Redis）维护历史上下文，并在请求中携带上下文 ID 与消息序列，以实现连续对话体验。