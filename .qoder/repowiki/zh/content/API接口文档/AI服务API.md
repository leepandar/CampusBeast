# AI服务API

<cite>
**本文引用的文件**   
- [AiController.java](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java)
- [AiService.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java)
- [AiServiceImpl.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java)
- [AiConfig.java](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java)
- [application.yml](file://beast-ai/src/main/resources/application.yml)
- [pom.xml](file://beast-ai/pom.xml)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [AiFeignClientFallback.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与限流](#性能与限流)
8. [错误处理与降级](#错误处理与降级)
9. [配置与第三方集成](#配置与第三方集成)
10. [提示词模板与参数示例](#提示词模板与参数示例)
11. [图片生成参数说明](#图片生成参数说明)
12. [对话接口、消息格式与会话状态](#对话接口消息格式与会话状态)
13. [缓存策略与优化建议](#缓存策略与优化建议)
14. [最佳实践](#最佳实践)
15. [故障排查指南](#故障排查指南)
16. [结论](#结论)

## 简介
本文件为AI服务模块的完整API文档，覆盖智能对话（故事生成）、内容生成与图片生成等能力。文档包含接口定义、请求/响应格式、配置项、第三方平台集成方式、限流与错误处理机制、性能优化与缓存策略，以及最佳实践与排障指南。

## 项目结构
AI服务采用分层架构：控制器层暴露HTTP接口，服务层封装对外部AI平台的调用逻辑，配置类集中管理外部平台参数；同时通过Feign客户端在业务模块中远程调用AI服务。

```mermaid
graph TB
Client["调用方<br/>如故事模块"] --> Feign["Feign客户端<br/>AiFeignClient"]
Feign --> Gateway["网关/注册中心<br/>Nacos"]
Gateway --> Controller["AI控制器<br/>AiController"]
Controller --> Service["AI服务实现<br/>AiServiceImpl"]
Service --> Config["AI配置<br/>AiConfig"]
Service --> External["外部AI平台API<br/>RestTemplate"]
```

图示来源
- [AiController.java:1-47](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L47)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [AiFeignClient.java:1-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L19)

章节来源
- [AiController.java:1-47](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L47)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [AiFeignClient.java:1-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L19)

## 核心组件
- 控制器层：提供REST接口，接收并校验请求体，返回统一响应对象。
- 服务层：组装外部AI平台请求参数，发起HTTP调用，解析响应或执行降级策略。
- 配置层：集中管理外部平台地址、模型、令牌及生成参数。
- 远程调用：通过Feign客户端跨服务调用AI接口，并提供失败降级。

章节来源
- [AiController.java:1-47](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L47)
- [AiService.java:1-9](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L1-L9)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [AiFeignClient.java:1-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L19)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

## 架构总览
下图展示了从业务模块到AI服务的整体调用链路，包括Feign远程调用、控制器路由、服务实现与外部平台交互。

```mermaid
sequenceDiagram
participant Biz as "业务模块"
participant Feign as "Feign客户端"
participant Ctrl as "AI控制器"
participant Svc as "AI服务实现"
participant Ext as "外部AI平台"
Biz->>Feign : "POST /ai/generate-story"
Feign->>Ctrl : "转发请求"
Ctrl->>Svc : "generateStoryResponse(prompt)"
Svc->>Ext : "HTTP POST 文本生成"
Ext-->>Svc : "返回文本结果"
Svc-->>Ctrl : "提取内容"
Ctrl-->>Biz : "统一响应R<String>"
```

图示来源
- [AiFeignClient.java:1-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L19)
- [AiController.java:1-47](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L47)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)

## 详细组件分析

### 接口定义与请求/响应格式
- 基础路径：/ai
- 通用响应：统一包装对象R<T>，包含code、message、data、timestamp字段。

1) 故事生成接口
- 方法：POST
- 路径：/ai/generate-story
- 请求体：
  - prompt: 字符串，必填
- 响应体：
  - data: 字符串（生成的故事内容）

2) 图片生成接口
- 方法：POST
- 路径：/ai/generate-image
- 请求体：
  - prompt: 字符串，必填
- 响应体：
  - data: 字符串（图片URL）

章节来源
- [AiController.java:23-33](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L33)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

### 服务实现与外部平台调用
- 文本生成：
  - 组装请求体：model、prompt、max_tokens、temperature
  - 使用RestTemplate向配置的apiUrl发起POST请求
  - 异常时记录日志并返回降级文案
- 图片生成：
  - 当前实现返回占位URL，异常时返回默认图片URL

```mermaid
flowchart TD
Start(["进入 generateStoryResponse"]) --> BuildReq["组装请求体<br/>model/prompt/max_tokens/temperature"]
BuildReq --> CallExt["RestTemplate 调用外部平台"]
CallExt --> Ok{"调用成功?"}
Ok -- 是 --> Extract["提取内容"]
Extract --> ReturnOk["返回结果"]
Ok -- 否 --> Fallback["记录错误日志并返回降级文案"]
Fallback --> End(["结束"])
ReturnOk --> End
```

图示来源
- [AiServiceImpl.java:24-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L24-L39)

章节来源
- [AiServiceImpl.java:24-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L24-L39)
- [AiServiceImpl.java:41-49](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L41-L49)

### 配置项说明
- 前缀：ai
- 字段：
  - api-key: 第三方平台密钥
  - api-url: 文本生成接口地址
  - model: 使用的模型名称
  - max-tokens: 最大生成长度
  - temperature: 随机性控制（0~1）

章节来源
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [application.yml:14-19](file://beast-ai/src/main/resources/application.yml#L14-L19)

### 远程调用与降级
- Feign客户端：
  - 服务名：beast-ai
  - 接口：/ai/generate-story、/ai/generate-image
  - 请求体：Map<String, String>，至少包含prompt键
- 降级实现：
  - 当AI服务不可用时，返回统一错误码503与提示信息

章节来源
- [AiFeignClient.java:10-18](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L10-L18)
- [AiFeignClientFallback.java:9-21](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L9-L21)

## 依赖关系分析
- 控制器依赖服务接口
- 服务实现依赖配置与HTTP客户端
- 业务模块通过Feign客户端远程调用AI服务
- 统一响应对象贯穿各层

```mermaid
classDiagram
class AiController {
+generateStory(request) R<String>
+generateImage(request) R<String>
}
class AiService {
+generateStoryResponse(prompt) String
+generateImage(prompt) String
}
class AiServiceImpl {
-aiConfig : AiConfig
-restTemplate : RestTemplate
+generateStoryResponse(prompt) String
+generateImage(prompt) String
}
class AiConfig {
+apiKey : String
+apiUrl : String
+model : String
+maxTokens : Integer
+temperature : Double
}
class AiFeignClient {
+generateStory(request) R<String>
+generateImage(request) R<String>
}
class R {
+code : int
+message : String
+data : T
+timestamp : long
}
AiController --> AiService : "调用"
AiServiceImpl ..|> AiService : "实现"
AiServiceImpl --> AiConfig : "读取配置"
AiServiceImpl --> RestTemplate : "HTTP调用"
AiFeignClient --> AiController : "远程调用"
AiController --> R : "返回统一响应"
```

图示来源
- [AiController.java:1-47](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L47)
- [AiService.java:1-9](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java#L1-L9)
- [AiServiceImpl.java:1-62](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L1-L62)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)
- [AiFeignClient.java:1-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L19)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

章节来源
- [pom.xml:19-52](file://beast-ai/pom.xml#L19-L52)

## 性能与限流
- 限流框架：已引入Sentinel依赖，可在应用层对热点接口进行限流与熔断保护。
- 监控指标：启用Actuator与Prometheus注册器，便于采集QPS、延迟等指标。
- 连接复用：建议使用可复用的RestTemplate实例（例如通过Bean注入），避免频繁创建带来的开销。
- 超时与重试：建议在RestTemplate中配置合理的超时时间，并结合Sentinel进行重试与退避策略。

章节来源
- [pom.xml:33-51](file://beast-ai/pom.xml#L33-L51)
- [application.yml:21-34](file://beast-ai/src/main/resources/application.yml#L21-L34)

## 错误处理与降级
- 服务内部：
  - 文本生成异常：记录错误日志，返回降级文案
  - 图片生成异常：返回默认图片URL
- 远程调用：
  - Feign降级：当AI服务不可用，返回503错误码与提示信息

章节来源
- [AiServiceImpl.java:35-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L35-L39)
- [AiServiceImpl.java:45-48](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L45-L48)
- [AiFeignClientFallback.java:12-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L12-L19)

## 配置与第三方集成
- 配置文件位置：application.yml
- 关键配置项：
  - ai.api-key：第三方平台密钥
  - ai.api-url：文本生成接口地址
  - ai.model：模型名称
  - ai.max-tokens：最大生成长度
  - ai.temperature：随机性控制
- 集成要点：
  - 将上述配置置于Nacos或本地配置中心，确保服务启动时可加载
  - 根据第三方平台规范调整请求体字段与鉴权头（当前实现未附加鉴权头，可按需扩展）

章节来源
- [application.yml:14-19](file://beast-ai/src/main/resources/application.yml#L14-L19)
- [AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)

## 提示词模板与参数示例
- 提示词模板（由业务模块构建）：
  - 角色设定：你是一个班级神兽成长故事的AI助手
  - 上下文信息：当前章节标题、章节内容
  - 用户输入：学生的输入
  - 任务要求：根据章节内容与用户输入，生成连贯的故事回复，推动剧情发展
- 参数示例（用于文本生成）：
  - model：text-davinci-003
  - max_tokens：500
  - temperature：0.7

章节来源
- [StoryServiceImpl.java:85-93](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L85-L93)
- [application.yml:17-19](file://beast-ai/src/main/resources/application.yml#L17-L19)

## 图片生成参数说明
- 当前实现：
  - 接口返回固定占位URL，未实现真实图片生成逻辑
  - 异常时返回默认图片URL
- 建议扩展：
  - 增加尺寸、风格、质量等参数（如width、height、style、quality）
  - 对接第三方图片生成平台，按平台规范组织请求体与鉴权头

章节来源
- [AiServiceImpl.java:41-49](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L41-L49)

## 对话接口、消息格式与会话状态
- 当前对话接口：
  - 以“故事生成”形式提供，每次请求独立，不包含历史消息与会话ID
- 消息格式：
  - 请求：仅包含prompt字段
  - 响应：统一响应对象中的data字段为文本内容
- 会话状态：
  - 当前未维护会话上下文与会话ID
  - 如需多轮对话，可在上层持久化历史消息并在构建提示词时拼接上下文

章节来源
- [AiController.java:23-33](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L33)
- [StoryServiceImpl.java:62-73](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L62-L73)

## 缓存策略与优化建议
- 请求级缓存：
  - 对相同prompt的文本生成结果进行短期缓存，减少重复调用
- 结果缓存：
  - 对热门提示词或固定场景的结果进行缓存，提升响应速度
- 连接池优化：
  - 复用RestTemplate实例，配置合理的连接池大小与超时
- 异步化：
  - 对于耗时较长的生成任务，可采用异步队列+回调模式，降低前端等待时间

[本节为通用优化建议，不直接分析具体文件]

## 最佳实践
- 参数校验：
  - 使用验证注解对prompt进行非空校验，避免无效请求
- 安全配置：
  - 将敏感配置（如api-key）放入配置中心，避免硬编码
- 容错设计：
  - 结合Sentinel进行限流与熔断，防止雪崩
- 可观测性：
  - 开启健康检查与指标采集，便于监控与告警
- 降级策略：
  - 在AI服务不可用时返回友好提示，保障用户体验

章节来源
- [AiController.java:35-45](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L35-L45)
- [application.yml:27-34](file://beast-ai/src/main/resources/application.yml#L27-L34)

## 故障排查指南
- 常见问题：
  - 外部平台不可达：检查ai.api-url与网络连通性
  - 鉴权失败：确认ai.api-key是否正确且有效
  - 限流触发：查看Sentinel控制台是否触发规则
  - 超时：调整RestTemplate超时配置
- 定位步骤：
  - 查看服务日志中的错误信息
  - 检查Feign降级是否被触发
  - 核对配置中心下发的配置项
  - 使用Actuator端点检查服务健康状态

章节来源
- [AiServiceImpl.java:35-39](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java#L35-L39)
- [AiFeignClientFallback.java:12-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java#L12-L19)
- [application.yml:27-34](file://beast-ai/src/main/resources/application.yml#L27-L34)

## 结论
AI服务模块提供了简洁稳定的文本与图片生成接口，具备统一的响应格式与基础的降级策略。通过合理配置与扩展，可进一步支持更丰富的参数、会话上下文管理与更强的稳定性保障。建议在生产环境完善鉴权、限流、缓存与监控体系，以获得更好的性能与可靠性。