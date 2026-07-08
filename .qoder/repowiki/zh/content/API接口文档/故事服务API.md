# 故事服务API

<cite>
**本文引用的文件**
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [StoryService.java](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)
- [StoryInteraction.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [PetFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java)
- [TaskFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java)
- [AiController.java](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细接口说明](#详细接口说明)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可用性考虑](#性能与可用性考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为“故事服务模块”的API接口文档，覆盖以下能力：
- 故事章节管理：按神兽获取章节、按ID查询章节、获取下一章节。
- 互动记录与进度保存：用户与故事的互动记录写入与返回。
- 内容生成AI集成：通过Feign调用AI服务生成故事回复。
- 数据模型与版本机制：章节与互动记录的数据结构及乐观锁版本字段。
- 关联关系：故事与神兽、任务的关联方式（基于外键与跨服务Feign）。
- 审核与发布：基于状态字段的发布控制。
- 统计与分析：当前未提供专用统计接口，给出扩展建议。

## 项目结构
故事服务位于 beast-story 模块，对外暴露 REST API；业务逻辑在 Service 层实现；实体类定义数据模型；通过 Feign 与 AI、宠物、任务等微服务交互。

```mermaid
graph TB
subgraph "beast-story"
SC["StoryController<br/>REST控制器"]
SS["StoryService<br/>接口"]
SSI["StoryServiceImpl<br/>实现类"]
E1["StoryChapter<br/>章节实体"]
E2["StoryInteraction<br/>互动实体"]
M1["StoryChapterMapper"]
M2["StoryInteractionMapper"]
end
subgraph "beast-common"
AF["AiFeignClient<br/>AI服务客户端"]
PF["PetFeignClient<br/>宠物服务客户端"]
TF["TaskFeignClient<br/>任务服务客户端"]
BE["BaseEntity<br/>基础实体(含version)"]
end
subgraph "beast-ai"
AC["AiController<br/>/ai/generate-*"]
end
SC --> SS
SS --> SSI
SSI --> M1
SSI --> M2
SSI --> AF
SSI --> PF
SSI --> TF
AF --> AC
E1 --> BE
E2 --> BE
```

图表来源
- [StoryController.java:1-71](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L1-L71)
- [StoryService.java:1-17](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java#L1-L17)
- [StoryServiceImpl.java:1-95](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L1-L95)
- [StoryChapter.java:1-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java#L1-L25)
- [StoryInteraction.java:1-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java#L1-L25)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [PetFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L24)
- [TaskFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L1-L17)
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)

章节来源
- [StoryController.java:1-71](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L1-L71)
- [StoryService.java:1-17](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java#L1-L17)
- [StoryServiceImpl.java:1-95](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L1-L95)
- [StoryChapter.java:1-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java#L1-L25)
- [StoryInteraction.java:1-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java#L1-L25)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [PetFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L24)
- [TaskFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L1-L17)
- [AiController.java:1-48](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L1-L48)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)

## 核心组件
- 控制器 StoryController：提供按神兽获取章节、按ID获取章节、获取下一章节、记录互动的接口。
- 服务接口 StoryService：定义章节查询、下一章节计算、互动处理等能力。
- 服务实现 StoryServiceImpl：封装查询条件、构建AI提示词、调用AI服务、持久化互动记录。
- 实体 StoryChapter：章节信息，包含标题、内容、排序、所属神兽、状态、AI生成内容等。
- 实体 StoryInteraction：互动记录，包含章节ID、学生ID、输入、AI回复、情绪类型与值等。
- 基础实体 BaseEntity：统一主键、创建/更新时间、软删除、乐观锁 version 字段。
- Feign 客户端：AiFeignClient、PetFeignClient、TaskFeignClient，分别对接AI、宠物、任务服务。

章节来源
- [StoryController.java:1-71](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L1-L71)
- [StoryService.java:1-17](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java#L1-L17)
- [StoryServiceImpl.java:1-95](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L1-L95)
- [StoryChapter.java:1-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java#L1-L25)
- [StoryInteraction.java:1-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java#L1-L25)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [AiFeignClient.java:1-20](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L1-L20)
- [PetFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L24)
- [TaskFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L1-L17)

## 架构总览
故事服务作为编排层，聚合章节与互动数据，并通过Feign与AI服务协作完成内容生成；同时可通过Feign访问宠物与任务服务以支持后续联动。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant StoryCtrl as "StoryController"
participant StorySvc as "StoryServiceImpl"
participant AI as "AiController(/ai/*)"
participant DB as "数据库"
Client->>StoryCtrl : POST /story/interact
StoryCtrl->>StorySvc : interact(chapterId, studentId, input)
StorySvc->>DB : 读取章节详情
StorySvc->>StorySvc : 构建prompt
StorySvc->>AI : POST /ai/generate-story(prompt)
AI-->>StorySvc : 返回故事文本
StorySvc->>DB : 插入互动记录
StorySvc-->>StoryCtrl : 返回互动结果
StoryCtrl-->>Client : R.success(互动结果)
```

图表来源
- [StoryController.java:50-57](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L50-L57)
- [StoryServiceImpl.java:55-83](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L55-L83)
- [AiController.java:23-27](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L27)

## 详细接口说明

### 通用约定
- 统一响应体：R<T>，包含 code、message、data。
- 认证鉴权：由网关或上游服务负责，本模块不直接处理登录态。
- 错误码：业务异常抛出时携带自定义code与message。

章节来源
- [StoryController.java:3-4](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L3-L4)
- [StoryController.java:35-38](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L35-L38)
- [StoryController.java:44-47](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L44-L47)
- [StoryController.java:53-56](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L53-L56)

### 章节管理接口

#### 按神兽获取已发布章节列表
- 方法：GET
- 路径：/story/beast/{beastId}/chapters
- 路径参数：
  - beastId：Long，神兽ID
- 成功响应：
  - data：List<StoryChapter>，按 chapterOrder 升序排列，仅返回 status=1 且未删除的章节
- 失败响应：
  - 无特定错误码，正常返回空列表

章节来源
- [StoryController.java:26-30](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L26-L30)
- [StoryServiceImpl.java:32-40](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L32-L40)
- [StoryChapter.java:11-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java#L11-L25)

#### 按ID获取章节详情
- 方法：GET
- 路径：/story/chapter/{id}
- 路径参数：
  - id：Long，章节ID
- 成功响应：
  - data：StoryChapter
- 失败响应：
  - 404：章节不存在

章节来源
- [StoryController.java:32-39](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L32-L39)

#### 获取下一章节
- 方法：GET
- 路径：/story/beast/{beastId}/next-chapter
- 路径参数：
  - beastId：Long，神兽ID
- 查询参数：
  - currentOrder：Integer，可选，默认0；返回大于该顺序的下一个已发布章节
- 成功响应：
  - data：StoryChapter
- 失败响应：
  - 404：没有更多章节

章节来源
- [StoryController.java:41-48](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L41-L48)
- [StoryServiceImpl.java:42-52](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L42-L52)

### 互动记录与进度保存接口

#### 记录一次互动并触发AI生成
- 方法：POST
- 路径：/story/interact
- 请求体：InteractRequest
  - chapterId：Long，必填
  - studentId：Long，必填
  - input：String，必填
- 成功响应：
  - data：StoryInteraction，包含学生输入与AI回复
- 失败响应：
  - 400：交互失败（例如章节不存在）

流程说明：
- 根据 chapterId 读取章节
- 构建 prompt（包含章节标题、内容与用户输入）
- 调用 AI 服务生成故事回复
- 将互动记录写入数据库并返回

章节来源
- [StoryController.java:50-57](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L50-L57)
- [StoryServiceImpl.java:55-83](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L55-L83)
- [AiFeignClient.java:13-14](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L13-L14)
- [AiController.java:23-27](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L27)

### 数据模型与版本管理机制

#### 章节实体 StoryChapter
- 关键字段：
  - id：主键
  - chapterTitle：章节标题
  - chapterContent：章节正文
  - chapterOrder：排序号
  - beastId：所属神兽ID
  - status：状态（1表示已发布）
  - aiGeneratedContent：AI生成的内容
  - 继承自 BaseEntity：createTime、updateTime、deleted、version

章节来源
- [StoryChapter.java:11-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java#L11-L25)
- [BaseEntity.java:15-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L15-L28)

#### 互动实体 StoryInteraction
- 关键字段：
  - id：主键
  - chapterId：章节ID
  - studentId：学生ID
  - studentInput：学生输入
  - aiResponse：AI回复
  - emotionType：情绪类型
  - emotionValue：情绪值
  - 继承自 BaseEntity：createTime、updateTime、deleted、version

章节来源
- [StoryInteraction.java:11-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java#L11-L25)
- [BaseEntity.java:15-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L15-L28)

#### 版本管理与并发控制
- 使用 @Version 注解的 version 字段进行乐观锁更新，避免并发写冲突。
- 建议在新增章节、更新章节内容或状态时，利用 version 保证一致性。

章节来源
- [BaseEntity.java:27-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L27-L28)

### 故事内容的增删改查操作示例
- 当前已提供的接口：
  - 读：按神兽获取章节列表、按ID获取章节详情、获取下一章节
  - 写：记录互动（会触发AI生成并落库）
- 缺失的CRUD接口（建议补充）：
  - 新增章节：POST /story/chapter
  - 更新章节：PUT /story/chapter/{id}
  - 删除章节：DELETE /story/chapter/{id}（软删除）
  - 批量导入/导出：用于运营后台
- 注意：
  - 发布控制通过 status 字段实现，建议新增/更新接口增加权限校验与状态流转规则。

章节来源
- [StoryController.java:26-48](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L26-L48)
- [StoryServiceImpl.java:32-52](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L32-L52)

### 故事与神兽、任务的关联关系
- 与神兽关联：
  - StoryChapter.beastId 指向 t_beast.id，用于组织同一神兽的故事线。
  - 可通过 PetFeignClient 获取神兽详情或经验等信息，以便在故事中体现成长反馈。
- 与任务关联：
  - 当前未建立直接外键，但可通过 TaskFeignClient 获取任务列表或详情，用于剧情任务驱动。
- 建议：
  - 在章节中增加 taskId 字段，或在互动后根据任务完成度推进剧情。

章节来源
- [StoryChapter.java:19](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java#L19)
- [PetFeignClient.java:15-22](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L15-L22)
- [TaskFeignClient.java:11-15](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L11-L15)
- [Beast.java:11-35](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L11-L35)
- [Task.java:11-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L11-L39)

### 审核流程与发布机制
- 发布控制：
  - 章节 status=1 视为已发布，查询接口仅返回已发布且未删除的章节。
- 建议流程：
  - 新增/编辑章节时，status 初始为 0（草稿），提交审核后变更为 1（已发布）。
  - 可引入独立审核接口与状态机，结合角色权限控制。

章节来源
- [StoryServiceImpl.java:36-38](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L36-L38)
- [StoryServiceImpl.java:46-48](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L46-L48)

### 互动数据统计与分析接口
- 现状：
  - 当前未提供统计与分析接口。
- 建议扩展：
  - 按章节统计互动次数、平均情绪值、用户留存等。
  - 按时间维度统计活跃用户数、互动峰值时段。
  - 提供分页与筛选参数（如日期范围、章节ID、学生ID）。

[本节为概念性建议，不直接分析具体文件]

### AI集成接口说明
- 调用链路：
  - 故事服务通过 AiFeignClient 调用 AI 服务的 /ai/generate-story 接口。
  - 请求体为 Map<String,String>，key=prompt，value为构建好的提示词。
  - 若AI服务不可用，返回兜底文案，确保用户体验。
- 图片生成：
  - 提供 /ai/generate-image 接口，可用于生成章节插图或神兽头像。

章节来源
- [AiFeignClient.java:13-17](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L13-L17)
- [AiController.java:23-33](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java#L23-L33)
- [StoryServiceImpl.java:62-73](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L62-L73)

## 依赖关系分析

```mermaid
classDiagram
class StoryController {
+getChaptersByBeastId(beastId)
+getChapterById(id)
+getNextChapter(beastId, currentOrder)
+interact(request)
}
class StoryService {
+getChaptersByBeastId(beastId) StoryChapter[]
+getNextChapter(beastId, currentOrder) StoryChapter
+interact(chapterId, studentId, input) StoryInteraction
}
class StoryServiceImpl {
-interactionMapper
-aiFeignClient
+getChaptersByBeastId()
+getNextChapter()
+interact()
-buildPrompt()
}
class StoryChapter
class StoryInteraction
class AiFeignClient {
+generateStory(request)
+generateImage(request)
}
class PetFeignClient {
+getBeastByClassId(classId)
+getBeastById(id)
+addExp(classId, request)
}
class TaskFeignClient {
+getTasks()
+getTaskById(id)
}
StoryController --> StoryService : "调用"
StoryService <|.. StoryServiceImpl : "实现"
StoryServiceImpl --> AiFeignClient : "调用"
StoryServiceImpl --> PetFeignClient : "可调用"
StoryServiceImpl --> TaskFeignClient : "可调用"
StoryChapter <|-- BaseEntity
StoryInteraction <|-- BaseEntity
```

图表来源
- [StoryController.java:16-71](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L16-L71)
- [StoryService.java:9-17](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java#L9-L17)
- [StoryServiceImpl.java:20-95](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L20-L95)
- [AiFeignClient.java:10-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L10-L19)
- [PetFeignClient.java:12-24](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L12-L24)
- [TaskFeignClient.java:8-17](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L8-L17)
- [BaseEntity.java:12-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L12-L30)

章节来源
- [StoryController.java:16-71](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L16-L71)
- [StoryService.java:9-17](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java#L9-L17)
- [StoryServiceImpl.java:20-95](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L20-L95)
- [AiFeignClient.java:10-19](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java#L10-L19)
- [PetFeignClient.java:12-24](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L12-L24)
- [TaskFeignClient.java:8-17](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L8-L17)
- [BaseEntity.java:12-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L12-L30)

## 性能与可用性考虑
- 查询优化：
  - 按神兽获取章节与下一章节均对 status、deleted 过滤并按 chapterOrder 排序，建议数据库索引覆盖 (beastId, status, deleted, chapterOrder)。
- 降级策略：
  - AI服务不可用时返回兜底文案，保障基本体验。
- 事务边界：
  - 互动写入使用事务，确保数据一致性。
- 缓存建议：
  - 热门章节可加入本地或分布式缓存，减少重复查询。
- 限流与熔断：
  - 对AI调用与外部Feign接口配置超时与熔断，避免雪崩。

[本节为通用指导，不直接分析具体文件]

## 故障排查指南
- 常见错误：
  - 404 章节不存在：检查章节ID是否正确、是否被软删除或状态非已发布。
  - 400 交互失败：检查请求体字段是否完整、章节是否存在。
  - AI服务不可用：查看Feign fallback分支，确认AI服务健康状态。
- 定位步骤：
  - 核对请求参数与路径。
  - 检查数据库记录是否存在且符合查询条件。
  - 查看AI服务日志与返回码。
  - 关注事务回滚与异常堆栈。

章节来源
- [StoryController.java:35-38](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L35-L38)
- [StoryController.java:44-47](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L44-L47)
- [StoryController.java:53-56](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java#L53-L56)
- [StoryServiceImpl.java:69-73](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java#L69-L73)

## 结论
故事服务提供了章节浏览、互动记录与AI内容生成的核心能力，并通过Feign与AI、宠物、任务等服务解耦协作。当前已具备基础的CRUD与互动流程，建议后续完善章节的增删改接口、审核发布工作流、统计分析与缓存策略，以提升系统完整性与性能。

[本节为总结性内容，不直接分析具体文件]

## 附录

### 数据模型图

```mermaid
erDiagram
STORY_CHAPTER {
bigint id PK
string chapter_title
text chapter_content
int chapter_order
bigint beast_id
int status
text ai_generated_content
datetime create_time
datetime update_time
int deleted
int version
}
STORY_INTERACTION {
bigint id PK
bigint chapter_id
bigint student_id
text student_input
text ai_response
string emotion_type
int emotion_value
datetime create_time
datetime update_time
int deleted
int version
}
BEAST {
bigint id PK
bigint class_id
string name
string species
int stage
int level
bigint exp
int energy
int health
int happiness
int affinity
string avatar
datetime create_time
datetime update_time
int deleted
int version
}
TASK {
bigint id PK
string task_name
string task_type
int difficulty
int exp_reward
int energy_reward
int health_reward
int happiness_reward
int affinity_reward
string description
string icon
int status
int repeat_type
int max_count
datetime create_time
datetime update_time
int deleted
int version
}
STORY_CHAPTER ||--o{ STORY_INTERACTION : "包含"
BEAST ||--o{ STORY_CHAPTER : "拥有"
```

图表来源
- [StoryChapter.java:11-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java#L11-L25)
- [StoryInteraction.java:11-25](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java#L11-L25)
- [Beast.java:11-35](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L11-L35)
- [Task.java:11-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L11-L39)
- [BaseEntity.java:15-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L15-L28)