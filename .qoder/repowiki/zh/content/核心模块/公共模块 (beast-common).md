# 公共模块 (beast-common)

<cite>
**本文引用的文件**   
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [IdGenerator.java](file://beast-common/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本章节面向 CampusBeast 项目的 beast-common 公共模块，系统性阐述基础实体、统一响应、全局异常处理、ID 生成与密码工具等通用能力的设计与使用方式。文档重点包括：
- BaseEntity 基础实体的设计模式与字段自动填充机制（ID 生成策略、时间戳管理、逻辑删除、乐观锁）
- 统一响应封装 R<T> 的结构与使用方法
- 全局异常处理机制 BusinessException 与 GlobalExceptionHandler 的实现原理
- IdGenerator 与 PasswordUtil 的功能和使用场景
- 在业务模块中继承与使用的最佳实践与扩展指导

## 项目结构
beast-common 提供跨服务复用的通用能力，主要包含以下包与职责：
- config: MyBatis Plus 元数据自动填充处理器
- entity: 基础实体类 BaseEntity
- exception: 业务异常与全局异常处理器
- response: 统一响应体 R<T>
- util: ID 生成器与密码工具

```mermaid
graph TB
subgraph "beast-common"
A["config/MyBatisPlusMetaHandler"] --> B["entity/BaseEntity"]
C["response/R"] --> D["exception/GlobalExceptionHandler"]
E["util/IdGenerator"] --> F["util/PasswordUtil"]
end
subgraph "业务模块"
G["user/entity/User"] --> B
H["pet/entity/Beast"] --> B
I["classs/entity/Classs"] --> B
J["task/entity/Task"] --> B
K["story/entity/StoryChapter"] --> B
end
```

图表来源
- [MyBatisPlusMetaHandler.java](file://beast-common/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [IdGenerator.java](file://beast-common/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)

章节来源
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [IdGenerator.java](file://beast-common/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)

## 核心组件
本节对公共模块的核心组件进行概览式说明，后续章节将深入展开。
- BaseEntity：定义所有实体共享的元信息字段，配合 MyBatis Plus 自动填充实现创建时间、更新时间、逻辑删除标记与乐观锁版本号的自动化维护。
- R<T>：统一的 API 响应封装，包含状态码、消息、数据与时间戳，并提供便捷工厂方法。
- BusinessException + GlobalExceptionHandler：业务异常类型与全局异常拦截器，保证异常可预期、可追踪、可返回统一格式。
- IdGenerator：提供 UUID 与雪花算法两种 ID 生成方式。
- PasswordUtil：基于 BCrypt 的密码加密与校验工具。

章节来源
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [IdGenerator.java](file://beast-common/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)

## 架构总览
下图展示了公共模块在整体系统中的位置以及关键交互关系：业务实体继承 BaseEntity；MyBatis Plus 通过 MetaObjectHandler 完成字段自动填充；控制器抛出或捕获异常后由全局异常处理器统一包装为 R<T> 返回；工具类被各模块按需调用。

```mermaid
graph TB
subgraph "公共层"
BE["BaseEntity"]
MP["MyBatisPlusMetaHandler"]
RH["R<T> 统一响应"]
GEH["GlobalExceptionHandler"]
BEG["BusinessException"]
IG["IdGenerator"]
PU["PasswordUtil"]
end
subgraph "业务层"
U["User 实体"]
P["Beast 实体"]
CL["Classs 实体"]
T["Task 实体"]
SC["StoryChapter 实体"]
end
U --> BE
P --> BE
CL --> BE
T --> BE
SC --> BE
MP --> BE
GEH --> RH
GEH --> BEG
U -.-> PU
U -.-> IG
P -.-> IG
CL -.-> IG
T -.-> IG
SC -.-> IG
```

图表来源
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [IdGenerator.java](file://beast-common/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)

## 详细组件分析

### BaseEntity 基础实体与自动填充机制
BaseEntity 定义了跨表通用的元信息字段，并通过注解与 MyBatis Plus 自动填充处理器协同工作：
- ID 生成策略：采用分布式自增 ID 策略，插入时由框架自动生成唯一主键。
- 时间戳管理：创建时间与更新时间分别在不同操作阶段自动填充。
- 逻辑删除：通过 deleted 标记位实现软删除，查询与更新均受其影响。
- 乐观锁：version 字段用于并发控制，更新时版本号递增，冲突则拒绝更新。

```mermaid
classDiagram
class BaseEntity {
+Long id
+LocalDateTime createTime
+LocalDateTime updateTime
+Integer deleted
+Integer version
}
class MyBatisPlusMetaHandler {
+insertFill(metaObject)
+updateFill(metaObject)
}
MyBatisPlusMetaHandler --> BaseEntity : "自动填充字段"
```

图表来源
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)

字段与行为要点
- id：主键，插入时自动生成，避免手动赋值带来的不一致风险。
- createTime：仅在插入时填充当前时间。
- updateTime：插入与更新时均填充当前时间，确保审计一致性。
- deleted：默认 0，表示未删除；逻辑删除由框架统一处理。
- version：默认 0，每次成功更新递增，防止覆盖更新。

最佳实践
- 所有持久化实体均应继承 BaseEntity，以获得一致的元信息与行为。
- 不要手动设置上述字段，交由自动填充机制管理，避免时序与一致性错误。
- 若需自定义填充逻辑，可在 MetaObjectHandler 中扩展 strictInsertFill/strictUpdateFill。

章节来源
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)

### 统一响应封装 R<T>
R<T> 是对外接口的标准响应体，包含：
- code：业务状态码
- message：提示信息
- data：业务数据
- timestamp：响应时间戳

提供静态工厂方法便于快速构造成功与失败响应，如 success、error、unauthorized、forbidden、notFound、badRequest 等。

```mermaid
classDiagram
class R~T~ {
+int code
+String message
+T data
+long timestamp
+success() R~T~
+success(data) R~T~
+success(message, data) R~T~
+error(code, message) R~T~
+error(message) R~T~
+unauthorized(message) R~T~
+forbidden(message) R~T~
+notFound(message) R~T~
+badRequest(message) R~T~
}
```

图表来源
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)

使用建议
- 控制器与服务层尽量返回 R<T>，保持接口风格一致。
- 结合全局异常处理器，将异常转换为 R<T> 返回，减少重复样板代码。
- 对于分页、列表等复杂结构，可将 data 设置为合适的泛型对象或集合。

章节来源
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)

### 全局异常处理机制
全局异常处理通过 @RestControllerAdvice 集中拦截各类异常，并返回统一的 R<T> 响应：
- BusinessException：业务异常，携带自定义 code 与 message，常用于参数校验失败、权限不足等场景。
- MethodArgumentNotValidException：参数校验异常，提取字段错误信息拼接返回。
- IllegalArgumentException：非法参数异常，直接透传消息。
- Exception：兜底异常，记录堆栈并返回系统内部错误提示。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Controller as "控制器"
participant Service as "业务服务"
participant GEH as "全局异常处理器"
participant R as "统一响应R<T>"
Client->>Controller : "发起请求"
Controller->>Service : "执行业务逻辑"
Service-->>Controller : "可能抛出BusinessException或其他异常"
Controller-->>GEH : "异常传播至全局处理器"
GEH->>GEH : "根据异常类型选择处理方法"
GEH->>R : "构造统一响应"
GEH-->>Client : "返回R<T>"
```

图表来源
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)

异常处理流程要点
- 优先匹配具体异常类型，再回退到通用异常。
- 日志记录应包含必要上下文，便于问题定位。
- 对外仅暴露友好消息，不泄露内部细节。

章节来源
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)

### 工具类 IdGenerator 与 PasswordUtil
IdGenerator
- uuid：生成无分隔符的 UUID 字符串，适用于需要字符串主键的场景。
- snowflakeId：基于雪花算法生成长整型唯一 ID，具备时间有序性与高吞吐特性。

PasswordUtil
- encrypt：使用 BCrypt 对明文密码进行加密。
- matches：校验明文与密文是否匹配。

```mermaid
flowchart TD
Start(["开始"]) --> Choice{"选择ID生成方式"}
Choice --> |UUID| GenUUID["生成无分隔符UUID"]
Choice --> |雪花| GenSnow["生成雪花ID"]
GenUUID --> End(["结束"])
GenSnow --> End
```

图表来源
- [IdGenerator.java](file://beast-common/src/main/java/com/campusbeast/common/util/IdGenerator.java)

使用建议
- 主键建议使用雪花算法，保证分布式环境下的单调递增与高性能。
- 当需要字符串主键或兼容旧系统时，可使用 UUID。
- 密码存储必须使用加密后的密文，严禁明文落库。

章节来源
- [IdGenerator.java](file://beast-common/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)

### 在业务模块中的继承与使用示例
以下为各业务模块实体继承 BaseEntity 的典型用法示意（以路径引用代替代码片段）：
- 用户实体：[User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- 宠物实体：[Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- 班级实体：[Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- 任务实体：[Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- 故事章节实体：[StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)

使用步骤
- 让业务实体继承 BaseEntity，获得 id、createTime、updateTime、deleted、version 等字段。
- 在保存或更新时，无需手动设置这些字段，交由自动填充机制处理。
- 在需要密码处理的场景中，调用 PasswordUtil.encrypt 与 matches。
- 在需要生成 ID 的场景，调用 IdGenerator.snowflakeId 或 uuid。

章节来源
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)

## 依赖关系分析
beast-common 作为基础依赖，被多个业务模块引入。下图展示关键依赖关系：

```mermaid
graph LR
Common["beast-common"] --> UserMod["beast-user"]
Common --> PetMod["beast-pet"]
Common --> ClassMod["beast-class"]
Common --> TaskMod["beast-task"]
Common --> StoryMod["beast-story"]
```

图表来源
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)

章节来源
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StoryChapter.java](file://beast-story/src/main/java/com/campusbeast/story/entity/StoryChapter.java)

## 性能考虑
- 雪花算法在高并发下具备良好吞吐与时序性，适合分布式主键生成。
- 自动填充在数据库层面减少额外 SQL 与往返开销，提升一致性。
- 乐观锁通过版本号控制并发更新，避免覆盖写，但需注意重试策略与用户体验。
- 全局异常处理器应避免在异常路径中进行昂贵操作，日志级别与采样策略需合理配置。

## 故障排查指南
常见问题与定位思路
- 主键重复或为空：检查是否手动设置了 id，确认自动填充是否生效。
- 时间戳不正确：确认 MetaObjectHandler 是否注册且未被覆盖。
- 逻辑删除导致查询不到数据：检查 deleted 字段值与查询条件。
- 乐观锁冲突：关注 version 字段变化与并发更新场景，必要时增加重试或提示。
- 异常未返回统一格式：确认全局异常处理器是否启用，异常类型是否正确抛出。

章节来源
- [MyBatisPlusMetaHandler.java](file://beast-common/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)

## 结论
beast-common 通过 BaseEntity、R<T>、全局异常处理与常用工具类，为整个 CampusBeast 体系提供了稳定、一致、可扩展的基础能力。遵循本文的最佳实践与扩展指导，可有效降低重复开发成本，提升系统一致性与可维护性。

## 附录
- 扩展建议
  - 在 MetaObjectHandler 中增加租户标识、操作人等审计字段填充。
  - 在 R<T> 中增加 traceId 或请求链路标识，便于全链路追踪。
  - 在异常处理中增加国际化消息支持，提升多语言体验。
  - 在 IdGenerator 中支持可配置的 workerId 与 dataCenterId，适配不同部署环境。