# 公共模块 (beast-common)

<cite>
**本文引用的文件**   
- [BaseEntity.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [R.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/response/R.java)
- [BusinessException.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [GlobalExceptionHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [IdGenerator.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [TenantContextHolder.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java)
- [TenantConstants.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/constant/TenantConstants.java)
- [MyBatisPlusConfig.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusConfig.java)
- [RedisUtils.java](file://beast-common/beast-common-redis/src/main/java/com/campusbeast/common/redis/util/RedisUtils.java)
- [SmsService.java](file://beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/service/SmsService.java)
- [AccessLog.java](file://beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/annotation/AccessLog.java)
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
</cite>

## 更新摘要
**变更内容**   
- beast-common模块已完全重构为6个独立子模块，需要更新模块结构和依赖关系说明
- 新增多租户支持、Redis缓存、短信服务、访问日志等能力
- 更新了各子模块的职责划分和依赖关系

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

**更新** 模块已重构为6个独立子模块，提供更细粒化的能力拆分和更清晰的职责边界。

## 项目结构
beast-common 现已重构为6个独立的子模块，每个子模块专注于特定的功能领域：

### 子模块概览
- **beast-common-core**: 核心基础能力，包含基础实体、统一响应、业务异常、工具类等
- **beast-common-mybatis**: MyBatis Plus 配置与增强，包含自动填充、分页、乐观锁、多租户等
- **beast-common-redis**: Redis 缓存相关配置和工具类
- **beast-common-sms**: 短信服务抽象与实现，支持阿里云、腾讯云等多厂商
- **beast-common-log**: 访问日志记录，基于注解的AOP切面实现
- **beast-common-feign**: Feign 客户端拦截器配置，用于微服务间调用

```mermaid
graph TB
subgraph "beast-common 核心层"
Core["beast-common-core"]
MyBatis["beast-common-mybatis"]
end
subgraph "beast-common 扩展层"
Redis["beast-common-redis"]
SMS["beast-common-sms"]
Log["beast-common-log"]
Feign["beast-common-feign"]
end
subgraph "核心组件"
BE["BaseEntity"]
R["R<T>"]
GEH["GlobalExceptionHandler"]
IG["IdGenerator"]
PU["PasswordUtil"]
TH["TenantContextHolder"]
end
Core --> BE
Core --> R
Core --> GEH
Core --> IG
Core --> PU
Core --> TH
MyBatis --> GEH
```

**图表来源**
- [BaseEntity.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [R.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/response/R.java)
- [GlobalExceptionHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [IdGenerator.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [TenantContextHolder.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java)

## 核心组件
本节对公共模块的核心组件进行概览式说明，后续章节将深入展开。
- BaseEntity：定义所有实体共享的元信息字段，配合 MyBatis Plus 自动填充实现创建时间、更新时间、逻辑删除标记与乐观锁版本号的自动化维护。
- R<T>：统一的 API 响应封装，包含状态码、消息、数据与时间戳，并提供便捷工厂方法。
- BusinessException + GlobalExceptionHandler：业务异常类型与全局异常拦截器，保证异常可预期、可追踪、可返回统一格式。
- IdGenerator：提供 UUID 与雪花算法两种 ID 生成方式。
- PasswordUtil：基于 BCrypt 的密码加密与校验工具。
- TenantContextHolder：线程安全的租户上下文管理，支持多租户数据隔离。

**更新** 新增了多租户支持、Redis缓存、短信服务、访问日志等扩展能力。

## 架构总览
下图展示了重构后的公共模块在整体系统中的位置以及关键交互关系：

```mermaid
graph TB
subgraph "beast-common-core 核心层"
BE["BaseEntity"]
R["R<T> 统一响应"]
BEG["BusinessException"]
IG["IdGenerator"]
PU["PasswordUtil"]
TH["TenantContextHolder"]
TC["TenantConstants"]
end
subgraph "beast-common-mybatis MyBatis增强层"
MPH["MyBatisPlusMetaHandler"]
MPC["MyBatisPlusConfig"]
GEH["GlobalExceptionHandler"]
TLH["BeastTenantLineHandler"]
TF["TenantFilter"]
end
subgraph "beast-common-redis 缓存层"
RC["RedisConfig"]
RU["RedisUtils"]
end
subgraph "beast-common-sms 短信层"
SC["SmsAutoConfiguration"]
SP["SmsProperties"]
SS["SmsService接口"]
ASIS["AliyunSmsServiceImpl"]
TSIS["TencentSmsServiceImpl"]
end
subgraph "beast-common-log 日志层"
AL["AccessLog注解"]
ALA["AccessLogAspect切面"]
end
subgraph "beast-common-feign 微服务层"
FIC["FeignInterceptorConfig"]
BFRI["BeastFeignRequestInterceptor"]
end
BE --> MPH
MPH --> TH
MPC --> TLH
GEH --> R
GEH --> BEG
RU --> RC
SS --> ASIS
SS --> TSIS
AL --> ALA
BFRI --> FIC
```

**图表来源**
- [BaseEntity.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [R.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/response/R.java)
- [BusinessException.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [IdGenerator.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/IdGenerator.java)
- [PasswordUtil.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [TenantContextHolder.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java)
- [TenantConstants.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/constant/TenantConstants.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [MyBatisPlusConfig.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusConfig.java)
- [GlobalExceptionHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [RedisUtils.java](file://beast-common/beast-common-redis/src/main/java/com/campusbeast/common/redis/util/RedisUtils.java)
- [SmsService.java](file://beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/service/SmsService.java)
- [AccessLog.java](file://beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/annotation/AccessLog.java)

## 详细组件分析

### BaseEntity 基础实体与自动填充机制
BaseEntity 定义了跨表通用的元信息字段，并通过注解与 MyBatis Plus 自动填充处理器协同工作：
- ID 生成策略：采用分布式自增 ID 策略，插入时由框架自动生成唯一主键。
- 时间戳管理：创建时间与更新时间分别在不同操作阶段自动填充。
- 逻辑删除：通过 deleted 标记位实现软删除，查询与更新均受其影响。
- 乐观锁：version 字段用于并发控制，更新时版本号递增，冲突则拒绝更新。
- 多租户支持：tenantId 字段用于数据隔离，自动从上下文获取并填充。

```mermaid
classDiagram
class BaseEntity {
+Long id
+LocalDateTime createTime
+LocalDateTime updateTime
+Integer deleted
+Integer version
+Long tenantId
}
class MyBatisPlusMetaHandler {
+insertFill(metaObject)
+updateFill(metaObject)
}
class TenantContextHolder {
+setTenantId(tenantId)
+getTenantId() Long
+clear()
}
MyBatisPlusMetaHandler --> BaseEntity : "自动填充字段"
MyBatisPlusMetaHandler --> TenantContextHolder : "获取租户ID"
```

**图表来源**
- [BaseEntity.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)
- [TenantContextHolder.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java)

字段与行为要点
- id：主键，插入时自动生成，避免手动赋值带来的不一致风险。
- createTime：仅在插入时填充当前时间。
- updateTime：插入与更新时均填充当前时间，确保审计一致性。
- deleted：默认 0，表示未删除；逻辑删除由框架统一处理。
- version：默认 0，每次成功更新递增，防止覆盖更新。
- tenantId：租户标识，自动从上下文获取并填充，支持多租户数据隔离。

**更新** 新增了 tenantId 字段支持多租户数据隔离。

最佳实践
- 所有持久化实体均应继承 BaseEntity，以获得一致的元信息与行为。
- 不要手动设置上述字段，交由自动填充机制管理，避免时序与一致性错误。
- 若需自定义填充逻辑，可在 MetaObjectHandler 中扩展 strictInsertFill/strictUpdateFill。
- 在多租户环境中，确保在请求开始时设置正确的租户ID。

章节来源
- [BaseEntity.java:14-38](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L14-L38)
- [MyBatisPlusMetaHandler.java:14-29](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java#L14-L29)
- [TenantContextHolder.java:14-30](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java#L14-L30)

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

**图表来源**
- [R.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/response/R.java)

使用建议
- 控制器与服务层尽量返回 R<T>，保持接口风格一致。
- 结合全局异常处理器，将异常转换为 R<T> 返回，减少重复样板代码。
- 对于分页、列表等复杂结构，可将 data 设置为合适的泛型对象或集合。

章节来源
- [R.java:12-60](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/response/R.java#L12-L60)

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

**图表来源**
- [GlobalExceptionHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [BusinessException.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [R.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/response/R.java)

异常处理流程要点
- 优先匹配具体异常类型，再回退到通用异常。
- 日志记录应包含必要上下文，便于问题定位。
- 对外仅暴露友好消息，不泄露内部细节。
- 支持HTTP状态码映射，将业务状态码转换为对应的HTTP状态码。

**更新** 增强了HTTP状态码映射功能，支持将业务状态码转换为标准的HTTP状态码。

章节来源
- [GlobalExceptionHandler.java:19-56](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L19-L56)
- [BusinessException.java:6-24](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/exception/BusinessException.java#L6-L24)
- [R.java:24-58](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/response/R.java#L24-L58)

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

**图表来源**
- [IdGenerator.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/IdGenerator.java)

使用建议
- 主键建议使用雪花算法，保证分布式环境下的单调递增与高性能。
- 当需要字符串主键或兼容旧系统时，可使用 UUID。
- 密码存储必须使用加密后的密文，严禁明文落库。

章节来源
- [IdGenerator.java:5-76](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/IdGenerator.java#L5-L76)
- [PasswordUtil.java:5-17](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L5-L17)

### 多租户支持机制
新增的多租户支持通过以下组件实现：
- TenantContextHolder：使用 ThreadLocal 存储当前请求的租户 ID，确保线程安全。
- TenantConstants：定义租户相关的常量，如请求头名称、内部调用标记等。
- MyBatisPlusMetaHandler：在插入时自动填充租户ID。
- BeastTenantLineHandler：MyBatis Plus 多租户拦截器，自动添加租户条件。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Filter as "过滤器"
participant TH as "TenantContextHolder"
participant MP as "MyBatisPlusMetaHandler"
participant DB as "数据库"
Client->>Filter : "请求(带TENANT-ID头)"
Filter->>TH : "设置租户ID"
TH->>TH : "ThreadLocal存储"
MP->>TH : "获取租户ID"
TH-->>MP : "返回租户ID"
MP->>DB : "INSERT语句(自动添加tenantId)"
DB-->>MP : "执行结果"
TH->>TH : "清理租户ID"
```

**图表来源**
- [TenantContextHolder.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java)
- [TenantConstants.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/constant/TenantConstants.java)
- [MyBatisPlusMetaHandler.java](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java)

**新增** 完整的多租户支持，包括上下文管理、常量定义、自动填充和数据隔离。

章节来源
- [TenantContextHolder.java:7-32](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java#L7-L32)
- [TenantConstants.java:6-23](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/constant/TenantConstants.java#L6-L23)
- [MyBatisPlusMetaHandler.java:19-23](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java#L19-L23)

### Redis 缓存工具
RedisUtils 提供了常用的 Redis 操作封装：
- set/get：基本的键值对存取操作
- set/delete：带过期时间的设置和删除操作
- increment/decrement：原子性增减操作
- hasKey/expire：键存在性检查和过期时间设置

```mermaid
classDiagram
class RedisUtils {
+StringRedisTemplate stringRedisTemplate
+set(key, value) void
+set(key, value, timeout, unit) void
+get(key) String
+delete(key) Boolean
+increment(key, delta) Long
+decrement(key, delta) Long
+hasKey(key) Boolean
+expire(key, timeout, unit) Boolean
}
```

**图表来源**
- [RedisUtils.java](file://beast-common/beast-common-redis/src/main/java/com/campusbeast/common/redis/util/RedisUtils.java)

**新增** Redis 缓存工具类，简化常用缓存操作。

章节来源
- [RedisUtils.java:15-75](file://beast-common/beast-common-redis/src/main/java/com/campusbeast/common/redis/util/RedisUtils.java#L15-L75)

### 短信服务抽象
SmsService 接口提供了统一的短信发送能力：
- send(phone, templateId, params)：发送短信的统一接口
- 支持多种短信服务商（阿里云、腾讯云等）
- 通过 Spring Boot 自动配置实现灵活切换

```mermaid
classDiagram
class SmsService {
+send(phone, templateId, params) boolean
}
class AliyunSmsServiceImpl {
+send(phone, templateId, params) boolean
}
class TencentSmsServiceImpl {
+send(phone, templateId, params) boolean
}
SmsService <|-- AliyunSmsServiceImpl
SmsService <|-- TencentSmsServiceImpl
```

**图表来源**
- [SmsService.java](file://beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/service/SmsService.java)

**新增** 短信服务抽象层，支持多厂商短信发送。

章节来源
- [SmsService.java:9-21](file://beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/service/SmsService.java#L9-L21)

### 访问日志注解
AccessLog 注解用于标注需要记录访问日志的 Controller 方法：
- value：接口描述信息
- 基于 AOP 切面实现，自动记录请求信息
- 非侵入式设计，只需添加注解即可启用

```mermaid
classDiagram
class AccessLog {
+String value
}
class AccessLogAspect {
+@Around("execution(...)")
+recordLog(joinPoint) Object
}
AccessLogAspect --> AccessLog : "解析注解"
```

**图表来源**
- [AccessLog.java](file://beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/annotation/AccessLog.java)

**新增** 访问日志注解，支持声明式的日志记录。

章节来源
- [AccessLog.java:16-23](file://beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/annotation/AccessLog.java#L16-L23)

### 在业务模块中的继承与使用示例
以下为各业务模块实体继承 BaseEntity 的典型用法示意（以路径引用代替代码片段）：
- 用户实体：[User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- 宠物实体：[Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- 班级实体：[Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)

使用步骤
- 让业务实体继承 BaseEntity，获得 id、createTime、updateTime、deleted、version、tenantId 等字段。
- 在保存或更新时，无需手动设置这些字段，交由自动填充机制处理。
- 在需要密码处理的场景中，调用 PasswordUtil.encrypt 与 matches。
- 在需要生成 ID 的场景，调用 IdGenerator.snowflakeId 或 uuid。
- 在多租户环境中，确保在请求开始时设置正确的租户ID。

**更新** 新增了 tenantId 字段的自动填充和多租户支持。

章节来源
- [User.java:11-26](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L11-L26)
- [Beast.java:11-34](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L11-L34)
- [Classs.java:11-22](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L11-L22)

## 依赖关系分析
beast-common 作为基础依赖，被多个业务模块引入。重构后的模块结构如下：

```mermaid
graph LR
subgraph "beast-common 核心模块"
Core["beast-common-core"]
MyBatis["beast-common-mybatis"]
Redis["beast-common-redis"]
SMS["beast-common-sms"]
Log["beast-common-log"]
Feign["beast-common-feign"]
end
subgraph "业务模块"
UserMod["beast-user"]
PetMod["beast-pet"]
ClassMod["beast-class"]
TaskMod["beast-task"]
StoryMod["beast-story"]
ShopMod["beast-shop"]
AI["beast-ai"]
Auth["beast-auth"]
Gateway["beast-gateway"]
API["beast-api"]
end
Core --> UserMod
Core --> PetMod
Core --> ClassMod
Core --> TaskMod
Core --> StoryMod
Core --> ShopMod
Core --> AI
Core --> Auth
MyBatis --> UserMod
MyBatis --> PetMod
MyBatis --> ClassMod
MyBatis --> TaskMod
MyBatis --> StoryMod
MyBatis --> ShopMod
MyBatis --> AI
MyBatis --> Auth
Redis --> UserMod
Redis --> PetMod
Redis --> ClassMod
Redis --> TaskMod
Redis --> StoryMod
Redis --> ShopMod
Redis --> AI
Redis --> Auth
SMS --> UserMod
SMS --> Auth
Log --> UserMod
Log --> PetMod
Log --> ClassMod
Log --> TaskMod
Log --> StoryMod
Log --> ShopMod
Log --> AI
Log --> Auth
Feign --> API
```

**图表来源**
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)

**更新** 模块结构已重构为6个独立子模块，提供更细粒化的依赖管理。

章节来源
- [User.java:4](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L4)
- [Beast.java:4](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L4)
- [Classs.java:4](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L4)

## 性能考虑
- 雪花算法在高并发下具备良好吞吐与时序性，适合分布式主键生成。
- 自动填充在数据库层面减少额外 SQL 与往返开销，提升一致性。
- 乐观锁通过版本号控制并发更新，避免覆盖写，但需注意重试策略与用户体验。
- 全局异常处理器应避免在异常路径中进行昂贵操作，日志级别与采样策略需合理配置。
- Redis 缓存可显著提升读取性能，但需注意缓存一致性和过期策略。
- 多租户查询通过拦截器自动添加条件，对性能影响较小。
- 短信服务采用异步发送模式，避免阻塞主业务流程。

**更新** 新增了 Redis 缓存、多租户、短信服务等组件的性能考虑。

## 故障排查指南
常见问题与定位思路
- 主键重复或为空：检查是否手动设置了 id，确认自动填充是否生效。
- 时间戳不正确：确认 MetaObjectHandler 是否注册且未被覆盖。
- 逻辑删除导致查询不到数据：检查 deleted 字段值与查询条件。
- 乐观锁冲突：关注 version 字段变化与并发更新场景，必要时增加重试或提示。
- 异常未返回统一格式：确认全局异常处理器是否启用，异常类型是否正确抛出。
- 多租户数据隔离失效：检查 TenantContextHolder 是否正确设置租户ID。
- Redis 连接失败：确认 Redis 配置和连接信息是否正确。
- 短信发送失败：检查短信服务商配置和模板ID是否正确。

**更新** 新增了多租户、Redis、短信服务等新组件的故障排查指南。

章节来源
- [MyBatisPlusMetaHandler.java:14-29](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusMetaHandler.java#L14-L29)
- [GlobalExceptionHandler.java:19-56](file://beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L19-L56)
- [TenantContextHolder.java:14-30](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java#L14-L30)
- [RedisUtils.java:15-75](file://beast-common/beast-common-redis/src/main/java/com/campusbeast/common/redis/util/RedisUtils.java#L15-L75)
- [SmsService.java:9-21](file://beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/service/SmsService.java#L9-L21)

## 结论
beast-common 通过重构为6个独立子模块，为整个 CampusBeast 体系提供了更加清晰、模块化、可扩展的基础能力。新的架构不仅保持了原有的 BaseEntity、R<T>、全局异常处理与常用工具类的稳定性，还新增了多租户支持、Redis缓存、短信服务、访问日志等强大的扩展能力。遵循本文的最佳实践与扩展指导，可有效降低重复开发成本，提升系统一致性与可维护性。

**更新** 模块重构后提供了更细粒化的能力拆分和更清晰的职责边界，为系统的扩展和维护提供了更好的基础。

## 附录
- 扩展建议
  - 在 MetaObjectHandler 中增加操作人等审计字段填充。
  - 在 R<T> 中增加 traceId 或请求链路标识，便于全链路追踪。
  - 在异常处理中增加国际化消息支持，提升多语言体验。
  - 在 IdGenerator 中支持可配置的 workerId 与 dataCenterId，适配不同部署环境。
  - 为 Redis 操作增加分布式锁支持，确保并发安全。
  - 为短信服务增加发送记录和重试机制。
  - 为访问日志增加敏感信息脱敏功能。
  - 考虑增加配置中心集成，支持动态配置更新。

**更新** 新增了针对新模块的扩展建议。