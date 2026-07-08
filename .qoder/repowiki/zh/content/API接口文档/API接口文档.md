# API接口文档

<cite>
**本文引用的文件**
- [beast-auth/.../AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-auth/.../SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
- [beast-common/.../R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [beast-common/.../GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [beast-user/.../UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)
- [beast-class/.../ClassController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java)
- [beast-class/.../SchoolController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java)
- [beast-pet/.../BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [beast-task/.../TaskController.java](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java)
- [beast-story/.../StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [beast-ai/.../AiController.java](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细接口说明](#详细接口说明)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为 CampusBeast 系统的 RESTful API 接口文档，覆盖认证鉴权、用户、班级与学校、神兽、任务、剧情以及 AI 能力等模块。文档包含：
- 所有对外暴露的 HTTP 端点（方法、路径、参数、响应格式、状态码）
- 统一的请求/响应结构与错误码定义
- 认证鉴权机制与 Token 使用方式
- 版本管理与向后兼容性说明
- Postman 集合与 Swagger 集成建议

## 项目结构
系统采用微服务架构，通过网关统一入口，各业务服务独立部署。API 统一以 /api 前缀对外暴露，内部服务间通过 Feign 调用。

```mermaid
graph TB
Client["客户端"] --> Gateway["网关(8080)<br/>统一前缀: /api<br/>鉴权过滤"]
Gateway --> Auth["认证服务(8081)<br/>/auth/*"]
Gateway --> User["用户服务(8082)<br/>/user/*"]
Gateway --> ClassSvc["班级服务(8083)<br/>/class/*"]
Gateway --> Pet["神兽服务(8084)<br/>/beast/*"]
Gateway --> Task["任务服务(8085)<br/>/task/*"]
Gateway --> Story["剧情服务(8086)<br/>/story/*"]
Gateway --> Ai["AI服务(8087)<br/>/ai/*"]
```

**图示来源**
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
- [beast-auth/.../AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-user/.../UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)
- [beast-class/.../ClassController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java)
- [beast-class/.../SchoolController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java)
- [beast-pet/.../BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [beast-task/.../TaskController.java](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java)
- [beast-story/.../StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)
- [beast-ai/.../AiController.java](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java)

**章节来源**
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)

## 核心组件
- 统一响应体 R：所有接口返回统一结构，包含 code、message、data、timestamp。
- 全局异常处理：捕获业务异常、参数校验异常、非法参数与未知异常，并转换为统一响应。
- 认证鉴权：基于 Sa-Token，在网关层进行登录态校验；登录成功后返回 token，后续请求携带该 token。

**章节来源**
- [beast-common/.../R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [beast-common/.../GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [beast-auth/.../SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)

## 架构总览
下图展示一次受保护接口的完整调用链：客户端经网关鉴权后路由到具体业务服务，服务内可能通过 Feign 调用其他服务（如认证服务调用用户服务）。

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "网关(SaToken过滤器)"
participant A as "认证服务(AuthController)"
participant U as "用户服务(UserController)"
participant S as "业务服务(示例 : 神兽/任务/剧情)"
C->>G : POST /api/auth/login {username,password}
G-->>A : 转发至 /auth/login
A->>U : 通过Feign查询用户信息
U-->>A : 返回用户数据
A-->>C : 返回{code,message,data : token}
C->>G : GET /api/beast/{id} (Header : token)
G->>G : 校验token有效性
G-->>S : 转发至 /beast/{id}
S-->>C : 返回统一响应体
```

**图示来源**
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
- [beast-auth/.../AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-user/.../UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)
- [beast-pet/.../BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)

## 详细接口说明

### 通用约定
- 基础路径：/api
- 认证方式：登录后获取 token，并在请求头中携带（由网关 Sa-Token 过滤器校验）
- 统一响应体字段：
  - code: 业务状态码
  - message: 提示信息
  - data: 业务数据
  - timestamp: 时间戳
- 分页参数：Page 对象通常包含 page、size 等字段（由 MyBatis Plus 插件提供）

**章节来源**
- [beast-common/.../R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)

### 认证与鉴权
- 登录
  - 方法：POST
  - 路径：/api/auth/login
  - 请求体：
    - username: 字符串，必填
    - password: 字符串，必填
  - 成功响应：
    - code: 200
    - message: "登录成功"
    - data: 字符串（token）
  - 失败响应：
    - code: 401
    - message: "用户名或密码错误"
- 登出
  - 方法：POST
  - 路径：/api/auth/logout
  - 成功响应：
    - code: 200
    - message: "退出成功"

注意：
- 登录成功后，客户端需保存 token，并在后续请求中携带（由网关过滤器校验）。
- 未登录访问受保护接口将返回 401。

**章节来源**
- [beast-auth/.../AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)

### 用户服务
- 列表查询
  - 方法：GET
  - 路径：/api/user/list
  - 查询参数：
    - page: 页码
    - size: 每页条数
    - nickname: 昵称模糊匹配（可选）
  - 成功响应：
    - code: 200
    - data: Page<User>
- 按ID查询
  - 方法：GET
  - 路径：/api/user/{id}
  - 成功响应：
    - code: 200
    - data: User
  - 失败响应：
    - code: 404
    - message: "用户不存在"
- 按用户名查询
  - 方法：GET
  - 路径：/api/user/username/{username}
  - 成功响应：
    - code: 200
    - data: User
  - 失败响应：
    - code: 404
    - message: "用户不存在"
- 创建用户
  - 方法：POST
  - 路径：/api/user
  - 请求体：
    - username: 字符串，必填
    - password: 字符串，必填
    - nickname: 字符串，必填
    - phone: 字符串，可选
    - userType: 字符串，可选
  - 成功响应：
    - code: 200
    - message: "创建成功"
    - data: User
- 更新用户
  - 方法：PUT
  - 路径：/api/user/{id}
  - 请求体：
    - nickname: 字符串，可选
    - phone: 字符串，可选
    - avatar: 字符串，可选
    - status: 整数，可选
  - 成功响应：
    - code: 200
    - message: "更新成功"
    - data: User
  - 失败响应：
    - code: 404
    - message: "用户不存在"
- 删除用户
  - 方法：DELETE
  - 路径：/api/user/{id}
  - 成功响应：
    - code: 200
    - message: "删除成功"

**章节来源**
- [beast-user/.../UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)

### 班级服务
- 列表查询
  - 方法：GET
  - 路径：/api/class/list
  - 查询参数：
    - page: 页码
    - size: 每页条数
    - schoolId: 学校ID（可选）
    - gradeId: 年级ID（可选）
  - 成功响应：
    - code: 200
    - data: Page<Classs>
- 按ID查询
  - 方法：GET
  - 路径：/api/class/{id}
  - 成功响应：
    - code: 200
    - data: Classs
  - 失败响应：
    - code: 404
    - message: "班级不存在"
- 创建班级
  - 方法：POST
  - 路径：/api/class
  - 请求体：
    - schoolId: 长整型，必填
    - gradeId: 长整型，必填
    - className: 字符串，必填
    - teacherId: 长整型，可选
  - 成功响应：
    - code: 200
    - message: "创建成功"
    - data: Classs

**章节来源**
- [beast-class/.../ClassController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java)

### 学校服务
- 列表查询
  - 方法：GET
  - 路径：/api/school/list
  - 查询参数：
    - page: 页码
    - size: 每页条数
    - schoolName: 学校名称模糊匹配（可选）
  - 成功响应：
    - code: 200
    - data: Page<School>
- 按ID查询
  - 方法：GET
  - 路径：/api/school/{id}
  - 成功响应：
    - code: 200
    - data: School
  - 失败响应：
    - code: 404
    - message: "学校不存在"
- 创建学校
  - 方法：POST
  - 路径：/api/school
  - 请求体：
    - schoolName: 字符串，必填
    - address: 字符串，可选
    - logo: 字符串，可选
  - 成功响应：
    - code: 200
    - message: "创建成功"
    - data: School
- 更新学校
  - 方法：PUT
  - 路径：/api/school/{id}
  - 请求体：
    - schoolName: 字符串，可选
    - address: 字符串，可选
    - logo: 字符串，可选
  - 成功响应：
    - code: 200
    - message: "更新成功"
    - data: School
  - 失败响应：
    - code: 404
    - message: "学校不存在"
- 删除学校
  - 方法：DELETE
  - 路径：/api/school/{id}
  - 成功响应：
    - code: 200
    - message: "删除成功"

**章节来源**
- [beast-class/.../SchoolController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java)

### 神兽服务
- 按ID查询
  - 方法：GET
  - 路径：/api/beast/{id}
  - 成功响应：
    - code: 200
    - data: Beast
  - 失败响应：
    - code: 404
    - message: "神兽不存在"
- 按班级ID查询
  - 方法：GET
  - 路径：/api/beast/class/{classId}
  - 成功响应：
    - code: 200
    - data: Beast
  - 失败响应：
    - code: 404
    - message: "班级神兽不存在"
- 创建神兽
  - 方法：POST
  - 路径：/api/beast
  - 请求体：
    - classId: 长整型，必填
    - name: 字符串，必填
    - species: 字符串，可选
  - 成功响应：
    - code: 200
    - message: "创建成功"
    - data: Beast
- 增加经验
  - 方法：POST
  - 路径：/api/beast/{id}/exp
  - 请求体：
    - exp: 整数，必填
    - source: 字符串，可选
  - 成功响应：
    - code: 200
    - message: "经验增加成功"
    - data: Beast

**章节来源**
- [beast-pet/.../BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)

### 任务服务
- 任务列表
  - 方法：GET
  - 路径：/api/task/list
  - 查询参数：
    - studentId: 学生ID（可选）
  - 成功响应：
    - code: 200
    - data: List<Task>
- 按ID查询
  - 方法：GET
  - 路径：/api/task/{id}
  - 成功响应：
    - code: 200
    - data: Task
  - 失败响应：
    - code: 404
    - message: "任务不存在"
- 创建任务
  - 方法：POST
  - 路径：/api/task
  - 请求体：
    - taskName: 字符串，必填
    - taskType: 字符串，可选
    - difficulty: 整数，可选
    - expReward: 整数，可选
    - energyReward: 整数，可选
    - healthReward: 整数，可选
    - happinessReward: 整数，可选
    - affinityReward: 整数，可选
    - description: 字符串，可选
    - icon: 字符串，可选
    - repeatType: 整数，可选
    - maxCount: 整数，可选
  - 成功响应：
    - code: 200
    - message: "创建成功"
    - data: Task
- 接受任务
  - 方法：POST
  - 路径：/api/task/accept
  - 请求体：
    - studentId: 长整型，必填
    - taskId: 长整型，必填
  - 成功响应：
    - code: 200
    - message: "任务已接受"
    - data: StudentTask
  - 失败响应：
    - code: 400
    - message: "无法接受任务"
- 完成任务
  - 方法：POST
  - 路径：/api/task/complete/{studentTaskId}
  - 查询参数：
    - classId: 长整型，必填
  - 成功响应：
    - code: 200
    - message: "任务完成"

**章节来源**
- [beast-task/.../TaskController.java](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java)

### 剧情服务
- 按神兽ID获取章节列表
  - 方法：GET
  - 路径：/api/story/beast/{beastId}/chapters
  - 成功响应：
    - code: 200
    - data: List<StoryChapter>
- 按ID获取章节
  - 方法：GET
  - 路径：/api/story/chapter/{id}
  - 成功响应：
    - code: 200
    - data: StoryChapter
  - 失败响应：
    - code: 404
    - message: "章节不存在"
- 获取下一章节
  - 方法：GET
  - 路径：/api/story/beast/{beastId}/next-chapter
  - 查询参数：
    - currentOrder: 整数，可选（默认0）
  - 成功响应：
    - code: 200
    - data: StoryChapter
  - 失败响应：
    - code: 404
    - message: "没有更多章节"
- 交互
  - 方法：POST
  - 路径：/api/story/interact
  - 请求体：
    - chapterId: 长整型，必填
    - studentId: 长整型，必填
    - input: 字符串，必填
  - 成功响应：
    - code: 200
    - message: "交互成功"
    - data: StoryInteraction
  - 失败响应：
    - code: 400
    - message: "交互失败"

**章节来源**
- [beast-story/.../StoryController.java](file://beast-story/src/main/java/com/campusbeast/story/controller/StoryController.java)

### AI服务
- 生成故事
  - 方法：POST
  - 路径：/api/ai/generate-story
  - 请求体：
    - prompt: 字符串，必填
  - 成功响应：
    - code: 200
    - data: 字符串（生成的故事内容）
- 生成图片
  - 方法：POST
  - 路径：/api/ai/generate-image
  - 请求体：
    - prompt: 字符串，必填
  - 成功响应：
    - code: 200
    - data: 字符串（图片URL）

**章节来源**
- [beast-ai/.../AiController.java](file://beast-ai/src/main/java/com/campusbeast/ai/controller/AiController.java)

## 依赖分析
- 网关层负责统一前缀与鉴权过滤，排除登录、注册与健康检查路径。
- 认证服务通过 Feign 调用用户服务进行用户信息查询与角色加载。
- 业务服务之间可通过 Feign 进行跨服务调用（例如认证服务需要用户信息）。

```mermaid
graph LR
Gateway["网关过滤器"] --> Auth["认证控制器"]
Auth --> UserClient["用户Feign客户端"]
UserClient --> UserController["用户控制器"]
Auth --> SaTokenConfig["SaToken配置(角色/权限)"]
```

**图示来源**
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
- [beast-auth/.../AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-auth/.../SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
- [beast-user/.../UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)

**章节来源**
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
- [beast-auth/.../AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-auth/.../SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
- [beast-user/.../UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)

## 性能考虑
- 分页查询：尽量使用分页参数减少数据传输量。
- 缓存策略：热点数据（如学校、班级、神兽基础信息）可引入 Redis 缓存。
- 限流熔断：对高频接口（如 AI 生成）启用 Sentinel 限流与降级。
- 异步处理：耗时操作（如 AI 生成）可采用异步回调或消息队列。

[本节为通用指导，不直接分析具体文件]

## 故障排查指南
- 业务异常：抛出 BusinessException 时，统一返回对应 code 与 message。
- 参数校验失败：MethodArgumentNotValidException 会被全局处理器捕获，返回 400 与校验错误信息。
- 非法参数：IllegalArgumentException 被捕获并返回 400。
- 系统异常：兜底捕获 Exception，返回 500 与友好提示。

```mermaid
flowchart TD
Start(["进入控制器"]) --> Validate["参数校验"]
Validate --> Valid{"校验通过?"}
Valid --> |否| Return400["返回400与错误信息"]
Valid --> |是| Business["执行业务逻辑"]
Business --> Success{"是否成功?"}
Success --> |是| Return200["返回200与数据"]
Success --> |否| ThrowBiz["抛出业务异常"]
ThrowBiz --> HandleBiz["全局异常处理返回错误码"]
Return400 --> End(["结束"])
Return200 --> End
HandleBiz --> End
```

**图示来源**
- [beast-common/.../GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [beast-common/.../R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)

**章节来源**
- [beast-common/.../GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [beast-common/.../R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)

## 结论
本文档提供了 CampusBeast 系统完整的 RESTful API 参考，涵盖认证鉴权与各业务模块接口规范。通过统一响应体与全局异常处理，确保前后端交互一致性与可维护性。建议结合网关鉴权与限流策略，保障系统稳定性与安全性。

[本节为总结性内容，不直接分析具体文件]

## 附录

### 统一响应体与错误码
- 统一响应体字段：
  - code: 整数，业务状态码
  - message: 字符串，提示信息
  - data: 任意类型，业务数据
  - timestamp: 长整型，时间戳
- 常见状态码：
  - 200: 成功
  - 400: 参数错误或业务拒绝
  - 401: 未认证
  - 403: 无权限
  - 404: 资源不存在
  - 500: 系统内部错误

**章节来源**
- [beast-common/.../R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [beast-common/.../GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)

### 认证与Token使用
- 登录成功后返回 token，客户端需在后续请求中携带该 token（由网关过滤器校验）。
- 受保护接口在未携带有效 token 时将返回 401。
- 角色与权限通过 Sa-Token 扩展接口从用户服务动态加载。

**章节来源**
- [beast-auth/.../AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [beast-auth/.../SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
- [beast-gateway/.../SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)

### 接口版本管理与向后兼容
- 当前所有接口均位于 /api 前缀下，未显式版本号。
- 建议未来采用 URL 版本化（如 /api/v1/...）或在请求头中指定版本，以保持向后兼容。
- 新增字段应遵循“只增不改”的原则，避免破坏既有客户端。

[本节为通用指导，不直接分析具体文件]

### Postman 集合与 Swagger 集成指南
- Postman 集合：
  - 新建环境变量 BASE_URL 指向网关地址（如 http://localhost:8080/api）。
  - 在每个请求的 Header 中添加 Authorization 或自定义 Token 键值（根据网关过滤器实现）。
  - 将登录接口作为前置步骤，保存返回的 token 到环境变量，供后续请求复用。
- Swagger 集成：
  - 在各服务引入 SpringDoc/OpenAPI 依赖，自动生成接口文档。
  - 配置网关聚合文档，便于统一查看。
  - 在网关层添加安全注解，使文档支持在线调试与鉴权。

[本节为通用指导，不直接分析具体文件]