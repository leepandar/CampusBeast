# 故事服务 (beast-story)

<cite>
**本文引用的文件**   
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)
- [StoryInteraction.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java)
- [StoryService.java](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [application.yml](file://beast-story/src/main/resources/application.yml)
- [init.sql](file://sql/init.sql)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可扩展性](#性能与可扩展性)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：API 使用示例与创作工具建议](#附录api-使用示例与创作工具建议)

## 简介
本文件为 CampusBeast 故事服务（beast-story）的综合技术文档，聚焦以下目标：
- 深入解释故事章节 StoryChapter 的结构设计与内容管理
- 详细说明用户互动记录 StoryInteraction 的收集与分析机制
- 阐述交互式故事的分支逻辑与剧情推进算法
- 介绍故事内容的版本管理与更新策略
- 提供故事服务的 API 接口使用示例与内容创作工具建议
- 补充故事推荐算法与用户偏好学习机制的设计思路
- 涵盖故事内容的审核流程与版权保护措施

## 项目结构
beast-story 模块采用分层架构：控制器层暴露 REST API，服务层封装业务逻辑，数据访问层基于 MyBatis-Plus，外部 AI 能力通过 Feign 调用。配置与数据库脚本位于 resources 与 sql 目录。

```mermaid
graph TB
subgraph "beast-story"
C["StoryController<br/>REST 接口"] --> S["StoryService / StoryServiceImpl<br/>业务逻辑"]
S --> M1["StoryChapterMapper"]
S --> M2["StoryInteractionMapper"]
S --> F["AiFeignClient<br/>远程AI服务"]
S --> DB[("MySQL<br/>t_story_chapter / t_story_interaction")]
end
```

图表来源
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [StoryService.java](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [init.sql](file://sql/init.sql)

章节来源
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [StoryService.java](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [application.yml](file://beast-story/src/main/resources/application.yml)
- [init.sql](file://sql/init.sql)

## 核心组件
- 实体模型
  - StoryChapter：章节主数据，包含标题、正文、顺序、关联神兽、状态与AI生成内容等字段
  - StoryInteraction：交互日志，记录学生输入、AI响应、情感类型与数值等
- 服务接口与实现
  - StoryService：定义按神兽获取章节、获取下一章节、交互处理等能力
  - StoryServiceImpl：实现查询、构建提示词、调用AI、落库交互记录等
- 控制器
  - StoryController：对外暴露章节列表、单章详情、下一章节、交互入口
- 外部依赖
  - AiFeignClient：通过 OpenFeign 调用 beast-ai 服务生成故事文本或图片

章节来源
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)
- [StoryInteraction.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java)
- [StoryService.java](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)

## 架构总览
故事服务在微服务体系中作为“AI剧情”子域，负责章节管理与交互编排，并通过 Feign 与 AI 服务协作。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Controller as "StoryController"
participant Service as "StoryServiceImpl"
participant AI as "AiFeignClient(beast-ai)"
participant DB as "MySQL"
Client->>Controller : POST /story/interact
Controller->>Service : interact(chapterId, studentId, input)
Service->>DB : 读取章节(StoryChapter)
Service->>Service : 构建提示词(buildPrompt)
Service->>AI : generateStory(prompt)
AI-->>Service : 返回AI回复或错误
Service->>DB : 写入交互记录(StoryInteraction)
Service-->>Controller : 返回交互结果
Controller-->>Client : R.success(...)
```

图表来源
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [init.sql](file://sql/init.sql)

## 详细组件分析

### 章节模型 StoryChapter 设计
- 字段职责
  - chapterTitle/chapterContent：章节标题与正文
  - chapterOrder：用于排序与推进
  - beastId：归属神兽，支撑多神兽多故事线
  - status：启用/禁用控制
  - aiGeneratedContent：缓存或保留AI生成的扩展内容
- 数据表映射
  - 对应 t_story_chapter，含索引 idx_beast_id、idx_chapter_order 以优化查询
- 复杂度与查询模式
  - 按神兽+状态+未删除过滤并按顺序排序，时间复杂度近似 O(logN + K)，K 为返回条数

章节来源
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)
- [init.sql](file://sql/init.sql)

### 互动记录 StoryInteraction 设计
- 字段职责
  - chapterId/studentId：定位章节与学生
  - studentInput/aiResponse：原始输入与AI回复
  - emotionType/emotionValue：情感标签与分值，便于后续分析与推荐
- 数据表映射
  - 对应 t_story_interaction，含索引 idx_chapter_id、idx_student_id 以支持按章节/学生聚合统计

章节来源
- [StoryInteraction.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java)
- [init.sql](file://sql/init.sql)

### 服务层：剧情推进与交互处理
- 关键方法
  - getChaptersByBeastId：按神兽ID拉取已启用且未删除的章节，按顺序升序
  - getNextChapter：在当前 order 基础上查找下一个可用章节
  - interact：校验章节存在→构建提示词→调用AI→落库交互记录
- 提示词构建
  - 将当前章节上下文与学生输入拼接，驱动AI生成连贯回复并推动剧情
- 事务与一致性
  - 交互过程标注事务注解，确保写入原子性

```mermaid
flowchart TD
Start(["进入 interact"]) --> Load["加载章节(StoryChapter)"]
Load --> Exists{"章节存在?"}
Exists -- 否 --> ReturnNull["返回空(由上层抛错)"]
Exists -- 是 --> BuildPrompt["构建提示词(buildPrompt)"]
BuildPrompt --> CallAI["调用AI生成回复(AiFeignClient)"]
CallAI --> AIFallback{"AI成功?"}
AIFallback -- 否 --> UseFallback["使用降级文案"]
AIFallback -- 是 --> UseAI["使用AI回复"]
UseFallback --> Save["写入交互记录(StoryInteraction)"]
UseAI --> Save
Save --> End(["返回交互对象"])
```

图表来源
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)

章节来源
- [StoryService.java](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)

### 控制器层：API 契约
- GET /story/beast/{beastId}/chapters：按神兽获取章节列表
- GET /story/chapter/{id}：按ID获取章节详情
- GET /story/beast/{beastId}/next-chapter：获取下一章节（可传 currentOrder）
- POST /story/interact：发起一次互动，返回交互记录

请求体 InteractRequest 字段
- chapterId：必填
- studentId：必填
- input：必填

章节来源
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)

### 外部AI集成
- 通过 @FeignClient 声明对 beast-ai 的调用
- 主要端点
  - POST /ai/generate-story：传入 prompt，返回故事文本
  - POST /ai/generate-image：用于配图生成（可选）
- 容错
  - 配置了 fallback 类，当AI不可用时返回降级文案

章节来源
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)

### 配置与环境
- 应用端口、Nacos 注册发现、数据源、Redis、MyBatis-Plus 全局逻辑删除、Sentinel、Actuator、日志级别等均在 application.yml 中配置
- 逻辑删除字段 deleted 默认值与映射规则已配置

章节来源
- [application.yml](file://beast-story/src/main/resources/application.yml)

## 依赖关系分析
- 内部依赖
  - StoryController → StoryService → StoryChapterMapper/StoryInteractionMapper → MySQL
  - StoryServiceImpl → AiFeignClient → beast-ai 服务
- 外部依赖
  - Nacos 服务发现
  - Sentinel 限流熔断
  - Actuator 健康检查
  - Redis（预留）

```mermaid
classDiagram
class StoryController {
+getChaptersByBeastId()
+getChapterById()
+getNextChapter()
+interact()
}
class StoryService {
<<interface>>
+getChaptersByBeastId()
+getNextChapter()
+interact()
}
class StoryServiceImpl {
-interactionMapper
-aiFeignClient
+getChaptersByBeastId()
+getNextChapter()
+interact()
-buildPrompt()
}
class AiFeignClient {
+generateStory()
+generateImage()
}
class StoryChapter
class StoryInteraction
StoryController --> StoryService : "调用"
StoryServiceImpl ..|> StoryService : "实现"
StoryServiceImpl --> AiFeignClient : "远程调用"
StoryServiceImpl --> StoryChapter : "读写"
StoryServiceImpl --> StoryInteraction : "写入"
```

图表来源
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [StoryService.java](file://beast-story/src/main/java/com/campusbeast/story/service/StoryService.java)
- [StoryServiceImpl.java](file://beast-story/src/main/java/com/campusbeast/story/service/impl/StoryServiceImpl.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)
- [StoryInteraction.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryInteraction.java)

## 性能与可扩展性
- 查询优化
  - 使用索引 idx_beast_id、idx_chapter_order 提升按神兽与顺序的检索效率
- 并发与一致性
  - 交互写入使用事务保证原子性；若未来引入并发写同一章节，可考虑乐观锁（已有 version 字段）
- 外部依赖容错
  - AI 服务失败时回退到固定文案，避免级联失败
- 可扩展点
  - 增加缓存层（如 Redis）缓存热门章节或AI生成结果
  - 异步化：将AI调用与落库解耦，先返回“进行中”，再回调或轮询获取结果
  - 分库分表：当交互记录增长较快时，可按 student_id 或 chapter_id 进行水平拆分

## 故障排查指南
- 常见问题
  - 章节不存在：GET /story/chapter/{id} 返回404
  - 没有更多章节：GET /story/beast/{beastId}/next-chapter 无结果
  - 交互失败：POST /story/interact 参数校验失败或章节不存在
- 定位步骤
  - 检查 Nacos 中 beast-ai 是否注册与健康
  - 查看 AI 调用链路日志，确认 prompt 构造与返回码
  - 核对数据库连接与逻辑删除字段配置
  - 使用 Actuator 健康检查端点验证服务状态

章节来源
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [application.yml](file://beast-story/src/main/resources/application.yml)

## 结论
beast-story 围绕“章节+互动”的双核模型，结合 AI 生成能力，实现了可推进、可互动的校园神兽故事体验。当前实现已覆盖基础的数据模型、API 与外部AI集成，具备向推荐、审核、版权保护等方向扩展的良好基础。

## 附录：API 使用示例与创作工具建议

### API 使用示例
- 获取某神兽的章节列表
  - 方法：GET
  - 路径：/story/beast/{beastId}/chapters
  - 说明：返回该神兽下已启用且未删除的章节，按 chapterOrder 升序
- 获取章节详情
  - 方法：GET
  - 路径：/story/chapter/{id}
  - 说明：根据章节ID返回详情，不存在则抛出业务异常
- 获取下一章节
  - 方法：GET
  - 路径：/story/beast/{beastId}/next-chapter?currentOrder=0
  - 说明：从指定顺序之后返回下一条可用章节
- 发起互动
  - 方法：POST
  - 路径：/story/interact
  - 请求体：{ chapterId, studentId, input }
  - 说明：构建提示词并调用AI，落库交互记录后返回

章节来源
- [StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)

### 内容创作工具建议
- 章节编辑器
  - 支持创建/编辑/排序/发布/下线章节，自动维护 chapterOrder 与 status
- 批量导入
  - 支持 CSV/JSON 批量导入章节，校验必填字段与顺序唯一性
- 预览与联动
  - 实时预览章节效果，并与神兽信息联动展示
- 版本与变更
  - 引入版本字段与变更日志，支持灰度发布与回滚

### 版本管理与更新策略
- 章节版本
  - 建议在 StoryChapter 中引入 version 字段，配合乐观锁防止并发覆盖
- 发布流程
  - 草稿→待审→已发布→下线，status 字段承载发布态
- 回滚与快照
  - 对重要章节建立快照表，支持快速回滚至历史版本

### 推荐算法与用户偏好学习
- 数据基础
  - 利用 StoryInteraction 中的 emotionType/emotionValue 与输入语义，构建用户偏好画像
- 推荐策略
  - 协同过滤：基于相似学生的互动序列推荐章节
  - 内容匹配：基于章节主题/关键词与用户偏好的相似度排序
  - 时序建模：对用户最近互动进行加权，动态调整推荐权重
- 冷启动
  - 对新用户采用热门章节或任务引导型章节优先推荐

### 审核流程与版权保护
- 审核流程
  - 自动生成内容需经人工或规则引擎审核后再发布
  - 敏感词过滤、重复检测、质量评分等前置校验
- 版权保护
  - 为章节与AI生成内容添加水印与指纹
  - 记录内容来源与作者信息，支持溯源与侵权投诉处理