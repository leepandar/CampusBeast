# Feign客户端设计

<cite>
**本文引用的文件**   
- [UserFeignClient.java](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java)
- [UserFeignClientFallback.java](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClientFallback.java)
- [PetFeignClient.java](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClient.java)
- [PetFeignClientFallback.java](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClientFallback.java)
- [TaskFeignClient.java](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClient.java)
- [TaskFeignClientFallback.java](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClientFallback.java)
- [AiFeignClient.java](file://beast-api/src/main/java/com/campusbeast/api/feign/AiFeignClient.java)
- [StudentFeignClient.java](file://beast-api/src/main/java/com/campusbeast/api/feign/StudentFeignClient.java)
- [BeastFeignClientConfig.java](file://beast-api/src/main/java/com/campusbeast/api/feign/config/BeastFeignClientConfig.java)
- [BeastFeignRequestInterceptor.java](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/interceptor/BeastFeignRequestInterceptor.java)
- [FeignInterceptorConfig.java](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/config/FeignInterceptorConfig.java)
- [TenantConstants.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/constant/TenantConstants.java)
- [TenantContextHolder.java](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java)
- [ClassApplication.java](file://beast-class/src/main/java/com/campusbeast/classs/ClassApplication.java)
- [PetApplication.java](file://beast-pet/src/main/java/com/campusbeast/pet/PetApplication.java)
- [AuthApplication.java](file://beast-auth/src/main/java/com/campusbeast/auth/AuthApplication.java)
- [TaskApplication.java](file://beast-task/src/main/java/com/campusbeast/task/TaskApplication.java)
- [StoryApplication.java](file://beast-story/src/main/java/com/campusbeast/story/StoryApplication.java)
</cite>

## 更新摘要
**变更内容**   
- Feign客户端从beast-common模块分离到beast-api模块，实现了更清晰的职责划分
- 新增beast-common-feign模块，包含统一的Feign拦截器配置和请求拦截器实现
- 新增BeastFeignRequestInterceptor实现跨服务认证、租户ID传递和内部调用标记功能
- 更新了Feign客户端的包路径和依赖关系
- 增强了多租户支持和微服务间安全通信能力

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能与稳定性优化](#性能与稳定性优化)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件围绕微服务间通信的OpenFeign客户端集群进行系统化文档化，重点覆盖以下方面：
- OpenFeign在声明式接口、负载均衡与服务发现中的角色与设计模式
- 各Feign客户端的接口设计与参数传递约定（用户、宠物、任务、AI、学生）
- 熔断降级机制的Fallback实现策略
- **新增** 统一的Feign请求拦截器实现跨服务认证、租户ID传递和内部调用标记
- Feign配置优化、超时设置与重试机制的最佳实践
- 多模块Feign客户端的统一启用与管理

## 项目结构
本项目采用多模块微服务架构。经过重构后，Feign客户端已重新组织为两个核心模块：
- **beast-api模块**：集中管理所有Feign客户端接口定义和降级实现
- **beast-common-feign模块**：提供统一的Feign拦截器配置和通用功能

每个FeignClient均配套一个Fallback类用于降级处理。响应体统一使用R<T>封装，便于跨服务一致化处理。

```mermaid
graph TB
subgraph "公共模块"
COMMON_FEIGN["beast-common-feign<br/>Feign拦截器配置"]
COMMON_CORE["beast-common-core<br/>租户上下文支持"]
FALLBACK["降级实现<br/>User/Pet/Task/Ai/Student Fallback"]
R_RESP["统一响应体 R<T>"]
end
subgraph "API模块"
API_FEIGN["beast-api<br/>Feign客户端接口定义"]
CONFIG["BeastFeignClientConfig<br/>自动装配配置"]
end
subgraph "业务模块"
CLASS_SVC["beast-class<br/>已启用@EnableFeignClients"]
PET_SVC["beast-pet<br/>已启用@EnableFeignClients"]
AUTH_SVC["beast-auth<br/>已启用@EnableFeignClients"]
TASK_SVC["beast-task<br/>已启用@EnableFeignClients"]
STORY_SVC["beast-story<br/>已启用@EnableFeignClients"]
end
subgraph "服务提供者"
USER_SVC["beast-user<br/>用户服务"]
AI_SVC["beast-ai<br/>AI服务"]
GATEWAY_SVC["beast-gateway<br/>网关层"]
end
API_FEIGN --> USER_SVC
API_FEIGN --> PET_SVC
API_FEIGN --> TASK_SVC
API_FEIGN --> AI_SVC
COMMON_FEIGN --> API_FEIGN
COMMON_CORE --> COMMON_FEIGN
FALLBACK --> API_FEIGN
API_FEIGN --> R_RESP
CLASS_SVC --> API_FEIGN
PET_SVC --> API_FEIGN
AUTH_SVC --> API_FEIGN
TASK_SVC --> API_FEIGN
STORY_SVC --> API_FEIGN
```

**图表来源**
- [BeastFeignClientConfig.java:10-12](file://beast-api/src/main/java/com/campusbeast/api/feign/config/BeastFeignClientConfig.java#L10-L12)
- [BeastFeignRequestInterceptor.java:18-19](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/interceptor/BeastFeignRequestInterceptor.java#L18-L19)
- [ClassApplication.java:10](file://beast-class/src/main/java/com/campusbeast/classs/ClassApplication.java#L10)
- [PetApplication.java:10](file://beast-pet/src/main/java/com/campusbeast/pet/PetApplication.java#L10)
- [AuthApplication.java:10](file://beast-auth/src/main/java/com/campusbeast/auth/AuthApplication.java#L10)
- [TaskApplication.java:10](file://beast-task/src/main/java/com/campusbeast/task/TaskApplication.java#L10)
- [StoryApplication.java:10](file://beast-story/src/main/java/com/campusbeast/story/StoryApplication.java#L10)

## 核心组件
- **声明式Feign客户端**：以接口形式定义HTTP调用契约，结合@FeignClient指定目标服务名与降级类，现位于beast-api模块
- **降级实现**：为每个FeignClient提供对应Fallback，返回统一的错误响应
- **统一响应体**：R<T>提供成功/失败/鉴权等便捷构造方法，保证跨服务一致性
- **新增** 统一的Feign请求拦截器：BeastFeignRequestInterceptor实现跨服务认证、租户ID传递和内部调用标记
- **新增** 统一的Feign拦截器配置：FeignInterceptorConfig注册全局拦截器
- **新增** 租户上下文支持：TenantContextHolder和TenantConstants提供多租户数据隔离能力

**更新** 新增了统一的Feign请求拦截器机制，实现了微服务间的身份透传、租户隔离和内部调用标识功能。

章节来源
- [UserFeignClient.java:12-24](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L12-L24)
- [UserFeignClientFallback.java:8-26](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClientFallback.java#L8-L26)
- [PetFeignClient.java:12-27](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClient.java#L12-L27)
- [PetFeignClientFallback.java:8-31](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClientFallback.java#L8-L31)
- [TaskFeignClient.java:8-17](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClient.java#L8-L17)
- [TaskFeignClientFallback.java:6-19](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClientFallback.java#L6-L19)
- [AiFeignClient.java:10-20](file://beast-api/src/main/java/com/campusbeast/api/feign/AiFeignClient.java#L10-L20)
- [StudentFeignClient.java:10-20](file://beast-api/src/main/java/com/campusbeast/api/feign/StudentFeignClient.java#L10-L20)
- [BeastFeignClientConfig.java:10-12](file://beast-api/src/main/java/com/campusbeast/api/feign/config/BeastFeignClientConfig.java#L10-L12)
- [BeastFeignRequestInterceptor.java:18-56](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/interceptor/BeastFeignRequestInterceptor.java#L18-L56)
- [FeignInterceptorConfig.java:12-21](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/config/FeignInterceptorConfig.java#L12-L21)
- [TenantConstants.java:6-24](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/constant/TenantConstants.java#L6-L24)
- [TenantContextHolder.java:7-33](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java#L7-L33)

## 架构总览
下图展示了调用方通过Feign客户端访问下游服务的整体流程，包括正常路径、降级路径以及新增的请求拦截器处理流程。

**更新** 新增了BeastFeignRequestRequestInterceptor的处理流程，展示了跨服务认证、租户ID传递和内部调用标记的实现机制。

```mermaid
sequenceDiagram
participant Caller as "调用方服务<br/>(Class/Pet/Auth/Task/Story)"
participant Interceptor as "BeastFeignRequestInterceptor<br/>请求拦截器"
participant Feign as "OpenFeign代理"
participant LB as "负载均衡/服务发现"
participant Target as "下游服务实例<br/>(User/Pet/Task/Ai)"
participant Fallback as "降级实现"
Caller->>Interceptor : 发起远程调用
Interceptor->>Interceptor : 1. 透传Authorization头
Interceptor->>Interceptor : 2. 添加FROM=Y内部调用标记
Interceptor->>Interceptor : 3. 透传TENANT-ID租户ID
Interceptor->>Feign : 发送带请求头的HTTP请求
Feign->>LB : 解析服务名并选择实例
LB-->>Feign : 返回实例地址
Feign->>Target : 发送HTTP请求(带认证和租户信息)
alt 正常返回
Target-->>Feign : 200 + R<T>
Feign-->>Caller : 返回R<T>
else 异常或超时
Feign->>Fallback : 触发降级
Fallback-->>Feign : 返回错误R<T>
Feign-->>Caller : 返回错误R<T>
end
```

**图表来源**
- [BeastFeignRequestInterceptor.java:22-53](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/interceptor/BeastFeignRequestInterceptor.java#L22-L53)
- [ClassApplication.java:10](file://beast-class/src/main/java/com/campusbeast/classs/ClassApplication.java#L10)
- [PetApplication.java:10](file://beast-pet/src/main/java/com/campusbeast/pet/PetApplication.java#L10)
- [AuthApplication.java:10](file://beast-auth/src/main/java/com/campusbeast/auth/AuthApplication.java#L10)
- [TaskApplication.java:10](file://beast-task/src/main/java/com/campusbeast/task/TaskApplication.java#L10)
- [StoryApplication.java:10](file://beast-story/src/main/java/com/campusbeast/story/StoryApplication.java#L10)

## 详细组件分析

### UserFeignClient（用户服务）
- 职责：声明式调用用户服务，支持按ID查询、按用户名查询、注册
- 关键路径
  - GET /user/{id}
  - GET /user/internal/username/{username}
  - POST /user/register
- 参数传递
  - 路径参数使用@PathVariable绑定
  - 请求体使用@RequestBody Map<String, Object>承载动态字段
- 降级策略
  - 所有方法统一返回503错误码与"用户服务暂时不可用"提示

```mermaid
classDiagram
class UserFeignClient {
+getUserById(id)
+getUserByUsername(username)
+register(request)
}
class UserFeignClientFallback {
+getUserById(id)
+getUserByUsername(username)
+register(request)
}
class R~T~ {
+success()
+error(code,message)
}
UserFeignClient <|.. UserFeignClientFallback : "实现"
UserFeignClient --> R~T~ : "返回"
UserFeignClientFallback --> R~T~ : "返回"
```

**图表来源**
- [UserFeignClient.java:12-24](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L12-L24)
- [UserFeignClientFallback.java:8-26](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClientFallback.java#L8-L26)

章节来源
- [UserFeignClient.java:12-24](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L12-L24)
- [UserFeignClientFallback.java:8-26](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClientFallback.java#L8-L26)

### PetFeignClient（宠物服务）
- 职责：声明式调用宠物服务，支持按班级获取神兽、按ID获取、经验值增加、全量列表
- 关键路径
  - GET /beast/class/{classId}
  - GET /beast/{id}
  - POST /beast/class/{classId}/exp
  - GET /beast/list
- 参数传递
  - 路径参数使用@PathVariable
  - 请求体使用@RequestBody Map<String, Object>
- 降级策略
  - 所有方法统一返回503错误码与"神兽服务暂时不可用"提示

```mermaid
classDiagram
class PetFeignClient {
+getBeastByClassId(classId)
+getBeastById(id)
+addExp(classId,request)
+getAllBeasts()
}
class PetFeignClientFallback {
+getBeastByClassId(classId)
+getBeastById(id)
+addExp(classId,request)
+getAllBeasts()
}
class R~T~ {
+success()
+error(code,message)
}
PetFeignClient <|.. PetFeignClientFallback : "实现"
PetFeignClient --> R~T~ : "返回"
PetFeignClientFallback --> R~T~ : "返回"
```

**图表来源**
- [PetFeignClient.java:12-27](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClient.java#L12-L27)
- [PetFeignClientFallback.java:8-31](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClientFallback.java#L8-L31)

章节来源
- [PetFeignClient.java:12-27](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClient.java#L12-L27)
- [PetFeignClientFallback.java:8-31](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClientFallback.java#L8-L31)

### TaskFeignClient（任务服务）
- 职责：声明式调用任务服务，支持任务列表与按ID查询
- 关键路径
  - GET /task/list
  - GET /task/{id}
- 参数传递
  - 路径参数使用@PathVariable
- 降级策略
  - 所有方法统一返回503错误码与"任务服务暂时不可用"提示

```mermaid
classDiagram
class TaskFeignClient {
+getTasks()
+getTaskById(id)
}
class TaskFeignClientFallback {
+getTasks()
+getTaskById(id)
}
class R~T~ {
+success()
+error(code,message)
}
TaskFeignClient <|.. TaskFeignClientFallback : "实现"
TaskFeignClient --> R~T~ : "返回"
TaskFeignClientFallback --> R~T~ : "返回"
```

**图表来源**
- [TaskFeignClient.java:8-17](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClient.java#L8-L17)
- [TaskFeignClientFallback.java:6-19](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClientFallback.java#L6-L19)

章节来源
- [TaskFeignClient.java:8-17](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClient.java#L8-L17)
- [TaskFeignClientFallback.java:6-19](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClientFallback.java#L6-L19)

### AiFeignClient（AI服务）
- 职责：声明式调用AI服务，支持故事生成与图片生成
- 关键路径
  - POST /ai/generate-story
  - POST /ai/generate-image
- 参数传递
  - 请求体使用@RequestBody Map<String, String>
- 降级策略
  - 所有方法统一返回503错误码与"AI服务暂时不可用"提示

```mermaid
classDiagram
class AiFeignClient {
+generateStory(request)
+generateImage(request)
}
class AiFeignClientFallback {
+generateStory(request)
+generateImage(request)
}
class R~T~ {
+success()
+error(code,message)
}
AiFeignClient <|.. AiFeignClientFallback : "实现"
AiFeignClient --> R~T~ : "返回"
AiFeignClientFallback --> R~T~ : "返回"
```

**图表来源**
- [AiFeignClient.java:10-20](file://beast-api/src/main/java/com/campusbeast/api/feign/AiFeignClient.java#L10-L20)

章节来源
- [AiFeignClient.java:10-20](file://beast-api/src/main/java/com/campusbeast/api/feign/AiFeignClient.java#L10-L20)

### StudentFeignClient（学生服务）
- 职责：声明式调用学生服务，支持学生信息查询和分数管理
- 关键路径
  - GET /student/{id}
  - POST /student/{id}/addScore
- 参数传递
  - 路径参数使用@PathVariable
  - 查询参数使用@RequestParam
- 降级策略
  - 所有方法统一返回503错误码与"学生服务暂时不可用"提示

```mermaid
classDiagram
class StudentFeignClient {
+getStudentById(id)
+addScore(id,score)
}
class StudentFeignClientFallback {
+getStudentById(id)
+addScore(id,score)
}
class R~T~ {
+success()
+error(code,message)
}
StudentFeignClient <|.. StudentFeignClientFallback : "实现"
StudentFeignClient --> R~T~ : "返回"
StudentFeignClientFallback --> R~T~ : "返回"
```

**图表来源**
- [StudentFeignClient.java:10-20](file://beast-api/src/main/java/com/campusbeast/api/feign/StudentFeignClient.java#L10-L20)

章节来源
- [StudentFeignClient.java:10-20](file://beast-api/src/main/java/com/campusbeast/api/feign/StudentFeignClient.java#L10-L20)

### BeastFeignRequestInterceptor（请求拦截器）
- 职责：实现跨服务认证、租户ID传递和内部调用标记的统一处理
- 核心功能
  - 透传Authorization请求头，实现微服务间用户身份传递
  - 添加FROM=Y内部调用标记，目标服务可据此跳过鉴权
  - 透传TENANT-ID请求头，实现多租户数据隔离
  - 支持Web线程和非Web线程（定时任务、MQ消费者）两种场景
- 处理流程
  - Web线程：从HttpServletRequest中获取认证信息和租户ID
  - 非Web线程：从TenantContextHolder中获取租户ID
  - 统一添加内部调用标记，标识为系统内部调用

```mermaid
flowchart TD
A[Feign请求发起] --> B{是否Web线程?}
B --> |是| C[获取HttpServletRequest]
B --> |否| D[从TenantContextHolder获取租户ID]
C --> E[提取Authorization头]
C --> F[提取TENANT-ID头]
D --> G[设置FROM=Y内部调用标记]
E --> H[添加到请求头]
F --> H
G --> I[发送到下游服务]
H --> I
```

**图表来源**
- [BeastFeignRequestInterceptor.java:22-53](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/interceptor/BeastFeignRequestInterceptor.java#L22-L53)

章节来源
- [BeastFeignRequestInterceptor.java:18-56](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/interceptor/BeastFeignRequestInterceptor.java#L18-L56)
- [FeignInterceptorConfig.java:12-21](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/config/FeignInterceptorConfig.java#L12-L21)
- [TenantConstants.java:6-24](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/constant/TenantConstants.java#L6-L24)
- [TenantContextHolder.java:7-33](file://beast-common/beast-common-core/src/main/java/com/campusbeast/common/context/TenantContextHolder.java#L7-L33)

### 统一响应体 R<T>
- 作用：为所有Feign调用提供一致的响应结构，包含状态码、消息、数据与时间戳
- 常用方法
  - success()/success(data)/success(message,data)
  - error(code,message)/error(message)
  - unauthorized()/forbidden()/notFound()/badRequest()

章节来源
- [UserFeignClient.java:3](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L3)
- [PetFeignClient.java:3](file://beast-api/src/main/java/com/campusbeast/api/feign/PetFeignClient.java#L3)
- [TaskFeignClient.java:3](file://beast-api/src/main/java/com/campusbeast/api/feign/TaskFeignClient.java#L3)
- [AiFeignClient.java:3](file://beast-api/src/main/java/com/campusbeast/api/feign/AiFeignClient.java#L3)
- [StudentFeignClient.java:3](file://beast-api/src/main/java/com/campusbeast/api/feign/StudentFeignClient.java#L3)

## 依赖分析
- 模块依赖
  - beast-api模块引入spring-cloud-starter-openfeign，启用Feign能力
  - beast-common-feign模块提供统一的拦截器配置和租户支持
  - 各业务模块依赖beast-api后，即可注入并使用上述Feign客户端
- 服务名映射
  - @FeignClient(name = "beast-user"/"beast-pet"/"beast-task"/"beast-ai")
  - 名称需与注册中心的服务名一致，以实现服务发现与负载均衡
- **新增** 统一的Feign客户端扫描配置
  - BeastFeignClientConfig配置@EnableFeignClients(basePackages = "com.campusbeast.api.feign")
  - 确保beast-api模块中的Feign客户端能被正确扫描和加载
- **新增** 统一的拦截器配置
  - FeignInterceptorConfig自动注册BeastFeignRequestInterceptor Bean
  - 所有使用Feign的服务自动获得跨服务认证和租户隔离能力

**更新** 新增了beast-common-feign模块的拦截器机制和beast-api模块的集中管理，简化了各模块的集成复杂度。

```mermaid
graph LR
BEAST_API["beast-api<br/>Feign客户端接口"]
COMMON_FEIGN["beast-common-feign<br/>拦截器配置"]
COMMON_CORE["beast-common-core<br/>租户支持"]
FEIGN_DEP["spring-cloud-starter-openfeign"]
LOADBALANCER["spring-cloud-starter-loadbalancer"]
BEAST_API --> FEIGN_DEP
BEAST_API --> LOADBALANCER
COMMON_FEIGN --> BEAST_API
COMMON_CORE --> COMMON_FEIGN
```

**图表来源**
- [BeastFeignClientConfig.java:10-12](file://beast-api/src/main/java/com/campusbeast/api/feign/config/BeastFeignClientConfig.java#L10-L12)
- [FeignInterceptorConfig.java:12-21](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/config/FeignInterceptorConfig.java#L12-L21)

章节来源
- [BeastFeignClientConfig.java:10-12](file://beast-api/src/main/java/com/campusbeast/api/feign/config/BeastFeignClientConfig.java#L10-L12)
- [FeignInterceptorConfig.java:12-21](file://beast-common/beast-common-feign/src/main/java/com/campusbeast/common/feign/config/FeignInterceptorConfig.java#L12-L21)

## 性能与稳定性优化
以下为面向生产环境的最佳实践建议（通用指导，不直接引用具体代码）：
- 连接池与并发
  - 合理配置底层HTTP客户端连接池大小与最大空闲连接数，避免线程饥饿
  - 对热点接口启用连接复用，减少握手开销
- 超时与重试
  - 针对读多写少接口设置较短的连接/读取超时，快速失败
  - 幂等GET接口可开启有限次数的自动重试；非幂等POST需谨慎，必要时在业务层实现补偿
- 熔断与限流
  - 基于Feign+Resilience4j/Sentinel实现熔断与限流，保护下游
  - 结合监控指标（成功率、延迟、错误码分布）动态调整阈值
- 序列化与负载
  - 优先使用轻量级JSON序列化器，避免大对象传输
  - 对大数据集分页返回，避免一次性拉取过多数据
- 日志与追踪
  - 开启Feign请求/响应日志（仅调试环境），配合链路追踪定位问题
- 降级策略
  - 降级应返回友好提示与兜底数据，避免雪崩
  - 区分不同场景的降级行为（如只读缓存、默认值、空集合）
- **新增** 请求拦截器优化
  - BeastFeignRequestInterceptor已实现高效的请求头处理，避免不必要的对象创建
  - TenantContextHolder使用ThreadLocal确保线程安全，注意及时清理防止内存泄漏
  - 支持Web和非Web线程场景，提升拦截器的适用性

## 故障排查指南
- 常见问题定位
  - 服务名不一致：确认@FeignClient的name与注册中心服务名一致
  - 网络连通性：检查网关/路由规则与防火墙策略
  - 超时频繁：查看下游服务耗时与资源占用，调整超时与重试策略
  - 降级触发：观察错误码与日志，确认是否因异常/超时导致
  - **新增** Feign客户端未启用：检查模块是否正确引入beast-api依赖
  - **新增** 包扫描配置错误：确认BeastFeignClientConfig的basePackages配置指向正确的包路径
  - **新增** 拦截器未生效：检查FeignInterceptorConfig是否正确注册Bean
  - **新增** 租户ID丢失：确认TenantContextHolder是否正确设置和清理
  - **新增** 认证信息丢失：检查上游服务是否正确传递Authorization头
- 快速验证步骤
  - 直接调用下游服务HTTP接口，确认服务可用
  - 临时关闭降级，观察真实异常堆栈
  - 打开Feign日志，核对请求URL、方法与参数
  - **新增** 检查请求拦截器日志，确认认证和租户信息是否正确传递
  - **新增** 验证FROM请求头是否正确设置为Y

**更新** 新增了请求拦截器相关的故障排查项，涵盖认证透传、租户隔离和内部调用标记的问题定位。

## 结论
本项目通过beast-api集中管理Feign客户端接口，beast-common-feign提供统一的拦截器配置，采用声明式接口与统一响应体，显著降低了跨服务调用的复杂度与耦合度。新增的BeastFeignRequestInterceptor实现了跨服务认证、租户隔离和内部调用标记，提升了系统的安全性和可维护性。配合合理的超时、重试、熔断与限流策略，可在保障稳定性的同时提升系统弹性与可观测性。

**更新** 新增了模块化设计和统一拦截器机制的优势总结，体现了更好的架构解耦和安全控制。

## 附录
- 接口清单与参数约定
  - 用户服务：按ID查询、按用户名查询、注册（Map传参）
  - 宠物服务：按班级获取、按ID获取、经验值增加（Map传参）、全量列表
  - 任务服务：任务列表、按ID查询
  - AI服务：故事生成、图片生成（Map传参）
  - 学生服务：按ID查询、分数增加（RequestParam传参）
- 统一响应体字段
  - code：状态码
  - message：提示信息
  - data：业务数据
  - timestamp：时间戳
- **新增** 请求头规范
  - Authorization：用户认证令牌
  - TENANT-ID：租户标识符
  - FROM：内部调用标记（值为Y）
- **新增** 模块职责划分
  - beast-api：Feign客户端接口定义和降级实现
  - beast-common-feign：统一的拦截器配置和通用功能
  - beast-common-core：租户上下文支持和常量定义
- **新增** 拦截器处理流程
  - Web线程：从HttpServletRequest提取认证和租户信息
  - 非Web线程：从TenantContextHolder获取租户信息
  - 统一添加内部调用标记，标识系统内部调用

**更新** 新增了请求头规范和模块职责划分的详细信息，体现了新的架构设计。