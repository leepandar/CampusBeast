# 认证服务 (beast-auth)

<cite>
**本文引用的文件**   
- [AuthConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/AuthConfig.java)
- [SaTokenConfig.java](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java)
- [AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [application.yml](file://beast-auth/src/main/resources/application.yml)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [UserFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java)
- [UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)
- [UserService.java](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java)
- [UserServiceImpl.java](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java)
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [SaTokenFilter.java](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可用性考虑](#性能与可用性考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：接口使用示例与集成指南](#附录接口使用示例与集成指南)

## 简介
本文件为 CampusBeast 认证服务（beast-auth）的详细技术文档，聚焦于基于 Sa-Token 的认证授权机制实现。内容涵盖配置项与安全策略、登录/登出流程、权限校验、密码加密存储、用户状态管理、网关鉴权过滤以及安全最佳实践与常见问题防护方案。读者可据此完成认证服务的部署、集成与运维排障。

## 项目结构
beast-auth 模块提供统一的认证能力，通过 Feign 调用 beast-user 获取用户信息，结合 Sa-Token 进行会话与权限控制；beast-gateway 在网关层统一拦截请求并执行鉴权。

```mermaid
graph TB
subgraph "认证服务(beast-auth)"
AC["AuthController<br/>登录/登出"]
SATC["SaTokenConfig<br/>角色/权限扩展"]
ACFG["AuthConfig"]
APPYML["application.yml<br/>Sa-Token配置"]
end
subgraph "通用能力(beast-common)"
PWD["PasswordUtil<br/>BCrypt加解密"]
UFC["UserFeignClient<br/>远程用户查询"]
end
subgraph "用户服务(beast-user)"
UC["UserController<br/>用户CRUD/按用户名查询"]
USI["UserServiceImpl<br/>按用户名查询(逻辑删除过滤)"]
UENT["User实体<br/>含status等字段"]
end
subgraph "网关(gateway)"
STF["SaTokenReactorFilter<br/>全局鉴权过滤"]
end
AC --> UFC
SATC --> UFC
UFC --> UC
UC --> USI
AC --> PWD
AC --> SATC
AC --> APPYML
STF --> AC
```

图示来源
- [AuthController.java:1-61](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L61)
- [SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [application.yml:34-44](file://beast-auth/src/main/resources/application.yml#L34-L44)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [UserFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L17)
- [UserController.java:45-52](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L45-L52)
- [UserServiceImpl.java:14-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L14-L19)
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)

章节来源
- [AuthController.java:1-61](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L61)
- [SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)

## 核心组件
- AuthController：对外暴露登录/登出接口，负责凭证校验与会话创建。
- SaTokenConfig：实现 StpInterface，提供角色/权限数据源（当前仅返回角色）。
- PasswordUtil：基于 BCrypt 的密码加密与匹配工具。
- UserFeignClient：Feign 客户端，用于从用户服务获取用户信息。
- UserController/UserServiceImpl：用户服务实现，提供按用户名查询及用户状态字段。
- SaTokenReactorFilter：网关侧全局鉴权过滤器，排除公开路径。

章节来源
- [AuthController.java:1-61](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L61)
- [SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [UserFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L17)
- [UserController.java:45-52](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L45-L52)
- [UserServiceImpl.java:14-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L14-L19)
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)

## 架构总览
认证服务采用“网关统一鉴权 + 认证服务集中登录”的模式。客户端访问受保护资源时，由网关的 SaTokenReactorFilter 校验 Token；登录成功后，认证服务签发 Token 并返回给客户端，后续请求携带该 Token 即可通过网关校验。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Gateway as "网关(SaTokenReactorFilter)"
participant Auth as "认证服务(AuthController)"
participant UserSvc as "用户服务(UserController)"
participant DB as "数据库"
Client->>Gateway : "GET /api/xxx (带Authorization)"
Gateway->>Gateway : "校验Token/权限"
alt "未登录或无权限"
Gateway-->>Client : "401/403"
else "已登录且有权"
Gateway->>Auth : "转发到业务接口"
Auth-->>Client : "业务响应"
end
Note over Client,Auth : "登录流程"
Client->>Auth : "POST /auth/login {username,password}"
Auth->>UserSvc : "GET /user/username/{username}"
UserSvc->>DB : "查询用户(含status)"
DB-->>UserSvc : "用户信息"
UserSvc-->>Auth : "用户信息"
Auth->>Auth : "比对密码(BCrypt)"
Auth->>Auth : "StpUtil.login(username)"
Auth-->>Client : "{token}"
```

图示来源
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)
- [AuthController.java:27-44](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L44)
- [UserFeignClient.java:14-15](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L14-L15)
- [UserController.java:45-52](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L45-L52)
- [UserServiceImpl.java:14-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L14-L19)

## 详细组件分析

### 认证控制器 (AuthController)
- 功能要点
  - 登录：根据用户名查询用户，校验密码后创建会话并返回 Token。
  - 登出：清除当前会话。
- 关键交互
  - 通过 UserFeignClient 调用用户服务获取用户信息。
  - 使用 PasswordUtil.matches 进行密码比对。
  - 使用 StpUtil.login 建立会话，并通过 StpUtil.getTokenValue 获取 Token。
- 错误处理
  - 用户不存在或密码错误抛出业务异常，统一返回 401。

```mermaid
flowchart TD
Start(["进入登录接口"]) --> FetchUser["调用用户服务获取用户信息"]
FetchUser --> UserFound{"是否找到用户?"}
UserFound -- "否" --> Err1["抛出401: 用户名或密码错误"]
UserFound -- "是" --> CheckPwd["使用BCrypt比对密码"]
CheckPwd --> PwdOk{"密码正确?"}
PwdOk -- "否" --> Err2["抛出401: 用户名或密码错误"]
PwdOk -- "是" --> Login["StpUtil.login(username)"]
Login --> GetToken["获取Token值"]
GetToken --> Return["返回成功响应{token}"]
```

图示来源
- [AuthController.java:27-44](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L44)
- [PasswordUtil.java:13-15](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L13-L15)

章节来源
- [AuthController.java:1-61](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L61)

### 权限与角色扩展 (SaTokenConfig)
- 功能要点
  - 实现 StpInterface，提供角色列表与权限列表。
  - 当前 getRoleList 通过 UserFeignClient 查询用户角色，getPermissionList 暂为空集合。
- 设计说明
  - 角色来源于用户服务返回的用户对象中的 role 字段。
  - 权限列表可扩展为从角色映射表或缓存中加载。

```mermaid
classDiagram
class SaTokenConfig {
+getPermissionList(loginId, loginType) String[]
+getRoleList(loginId, loginType) String[]
-userFeignClient : UserFeignClient
}
class UserFeignClient {
+getUserByUsername(username) R~Object~
}
SaTokenConfig --> UserFeignClient : "远程获取用户信息"
```

图示来源
- [SaTokenConfig.java:21-43](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L21-L43)
- [UserFeignClient.java:14-15](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L14-L15)

章节来源
- [SaTokenConfig.java:1-45](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L1-L45)

### 密码加密与用户状态
- 密码加密
  - 使用 BCryptPasswordEncoder 进行哈希加密与匹配，避免明文存储。
- 用户状态
  - 用户实体包含 status 字段，可用于启用/禁用账号；查询时建议结合状态位进行二次校验。
- 用户查询
  - 用户服务按用户名查询时过滤逻辑删除记录，确保只返回有效用户。

章节来源
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [UserServiceImpl.java:14-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L14-L19)

### 网关鉴权过滤 (SaTokenReactorFilter)
- 功能要点
  - 全局拦截所有请求，校验 Authorization 头中的 Token。
  - 排除登录、注册与健康检查路径，避免重复鉴权。
- 配置要点
  - 设置登录回调地址与排除路径列表。

章节来源
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)

### 配置项与安全策略 (application.yml)
- Sa-Token 关键配置
  - token-name：请求头名称（默认 Authorization）。
  - token-style：UUID 风格。
  - is-logout-clear-login：登出是否清理登录态。
  - is-concurrent：是否允许并发登录。
  - is-share：是否共享登录态。
  - timeout：Token 有效期（秒）。
  - activity-timeout：活跃超时（-1 表示不限制）。
  - is-read-header：是否从请求头读取 Token。
- 其他
  - Redis 作为会话存储（默认），需确保连接可用。
  - Nacos 服务发现配置。

章节来源
- [application.yml:34-44](file://beast-auth/src/main/resources/application.yml#L34-L44)
- [application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)

## 依赖关系分析
- 认证服务依赖
  - 用户服务：通过 UserFeignClient 获取用户信息与角色。
  - 通用工具：PasswordUtil 提供密码加密能力。
  - Sa-Token：提供会话管理与鉴权扩展点。
- 网关依赖
  - Sa-Token Reactor 过滤器：统一鉴权入口。

```mermaid
graph LR
Auth["beast-auth"] --> Common["beast-common"]
Auth --> User["beast-user"]
Gateway["gateway"] --> Auth
Common --> User
```

图示来源
- [UserFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L17)
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)

章节来源
- [UserFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L17)
- [SaTokenFilter.java:1-19](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L1-L19)

## 性能与可用性考虑
- 会话存储
  - 默认使用 Redis 存储会话，需保证高可用与低延迟。
- 并发登录
  - is-concurrent=true 允许多端同时在线，可根据业务调整。
- 令牌有效期
  - timeout=86400 表示一天有效，结合 activity-timeout 控制空闲过期。
- 角色/权限缓存
  - 建议在 SaTokenConfig 中对角色/权限结果进行本地或分布式缓存，降低远端调用频率。
- 限流与熔断
  - 结合 Sentinel 对认证接口进行限流与降级保护。

[本节为通用指导，无需源码引用]

## 故障排查指南
- 登录失败
  - 检查用户是否存在、密码是否正确、用户状态是否启用。
  - 确认用户服务正常返回用户信息。
- 鉴权失败
  - 检查网关排除路径是否包含登录接口。
  - 确认请求头 Authorization 是否携带正确的 Token。
- 会话失效
  - 检查 Redis 连通性与 Sa-Token 配置。
  - 核对 timeout 与 activity-timeout 设置是否符合预期。
- 角色/权限为空
  - 检查用户服务返回的 role 字段是否为空。
  - 确认 SaTokenConfig.getRoleList 逻辑是否正常执行。

章节来源
- [AuthController.java:27-44](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L44)
- [SaTokenFilter.java:12-16](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L12-L16)
- [SaTokenConfig.java:27-43](file://beast-auth/src/main/java/com/campusbeast/auth/config/SaTokenConfig.java#L27-L43)

## 结论
beast-auth 以 Sa-Token 为核心，结合网关统一鉴权与用户服务提供的用户信息，实现了简洁可靠的认证授权体系。通过合理的配置与扩展点，可在保持轻量化的同时满足多端登录、角色权限控制与高可用需求。建议在生产环境完善权限数据源、引入缓存与监控告警，并遵循安全最佳实践。

[本节为总结性内容，无需源码引用]

## 附录：接口使用示例与集成指南

### 认证接口定义
- 登录
  - 方法：POST
  - 路径：/auth/login
  - 请求体：包含 username、password
  - 响应：成功返回 token
- 登出
  - 方法：POST
  - 路径：/auth/logout
  - 响应：成功提示退出

章节来源
- [AuthController.java:27-50](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L50)

### 集成步骤
- 网关层
  - 确保 SaTokenReactorFilter 已启用，并正确配置排除路径（如登录、注册、健康检查）。
- 客户端
  - 登录成功后保存服务端返回的 token。
  - 后续请求在请求头添加 Authorization: <token>。
- 业务服务
  - 如需在业务层判断角色/权限，可通过 Sa-Token 注解或编程式 API 进行校验。

章节来源
- [SaTokenFilter.java:12-16](file://beast-gateway/src/main/java/com/campusbeast/gateway/filter/SaTokenFilter.java#L12-L16)

### 安全最佳实践
- 密码安全
  - 始终使用 BCrypt 加密存储，禁止明文。
- 传输安全
  - 生产环境强制 HTTPS，防止中间人攻击。
- 令牌管理
  - 合理设置 token 有效期与活跃超时；必要时支持刷新机制。
- 最小权限原则
  - 按需分配角色与权限，避免过度授权。
- 输入校验与防重放
  - 对登录接口增加验证码、速率限制与防重放策略。
- 审计与监控
  - 记录登录/登出与鉴权失败日志，接入监控告警。

[本节为通用指导，无需源码引用]