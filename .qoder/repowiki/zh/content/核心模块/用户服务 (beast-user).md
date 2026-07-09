# 用户服务 (beast-user)

<cite>
**本文引用的文件**   
- [UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)
- [UserService.java](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java)
- [UserServiceImpl.java](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java)
- [UserMapper.java](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [UserFeignClient.java](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java)
- [UserFeignClientFallback.java](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClientFallback.java)
- [init.sql](file://sql/init.sql)
</cite>

## 更新摘要
**变更内容**   
- 增强了用户服务的安全机制，在公开API中显式隐藏敏感信息
- 新增了内部接口端点用于服务间安全调用
- 完善了认证流程中的密码验证逻辑
- 优化了数据脱敏处理策略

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
本文件为 CampusBeast 用户服务（beast-user）的综合技术文档，聚焦以下目标：
- 数据模型设计：用户实体 User、角色 Role、用户角色关联 UserRole
- 用户 CRUD 业务逻辑与接口
- RBAC 权限模型设计与实现机制
- 用户状态管理与数据完整性约束
- API 使用示例与集成方式
- 数据迁移策略与性能优化建议
- 隐私保护与数据安全考量

## 项目结构
beast-user 模块采用分层架构：控制器层暴露 REST 接口，服务层封装业务逻辑，持久层基于 MyBatis-Plus 的 BaseMapper。公共能力（统一响应体、异常、密码工具、基础实体等）位于 beast-common。

```mermaid
graph TB
subgraph "beast-user"
UC["UserController"] --> US["UserService / UserServiceImpl"]
US --> UM["UserMapper"]
UM --> DB[("MySQL")]
U["User"] --- Rl["Role"]
U --- UR["UserRole"]
end
subgraph "beast-common"
BE["BaseEntity"]
PU["PasswordUtil"]
RESP["R<T>"]
EX["BusinessException"]
end
U --> BE
Rl --> BE
UR --> BE
UC --> RESP
UC --> EX
UC --> PU
```

图表来源
- [UserController.java:1-151](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L151)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [UserMapper.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java#L1-L10)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)

章节来源
- [README.md:57-77](file://README.md#L57-L77)

## 核心组件
- 实体模型
  - User：用户基本信息、认证凭据、类型与状态
  - Role：角色定义（编码、名称）
  - UserRole：用户与角色的多对多中间表
- 服务与控制器
  - UserService / UserServiceImpl：提供按用户名查询等扩展方法
  - UserController：提供分页列表、按 ID/用户名查询、创建、更新、删除等接口，包含安全增强的数据脱敏机制
- 公共能力
  - BaseEntity：统一主键、时间戳、逻辑删除、乐观锁字段
  - PasswordUtil：BCrypt 加解密校验
  - R<T>：统一响应体
  - BusinessException：业务异常封装

章节来源
- [UserController.java:1-151](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L151)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)

## 架构总览
用户服务对外暴露 REST 接口，内部通过 MyBatis-Plus 访问 MySQL；认证流程由认证服务（beast-auth）调用用户服务的 Feign 客户端完成。安全机制确保敏感信息不会泄露到外部接口。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Gateway as "网关"
participant Auth as "认证服务(AuthController)"
participant UserSvc as "用户服务(UserController)"
participant DB as "数据库"
Client->>Gateway : "POST /auth/login"
Gateway->>Auth : "转发登录请求"
Auth->>UserSvc : "Feign 获取用户信息(内部接口)"
UserSvc-->>Auth : "返回完整用户数据(含密码)"
Auth->>Auth : "校验密码(BCrypt)"
Auth-->>Client : "返回令牌(不含敏感信息)"
```

图表来源
- [AuthController.java:29-46](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L29-L46)
- [UserController.java:59-66](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L59-L66)
- [UserFeignClient.java:18-19](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L18-L19)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)

## 详细组件分析

### 数据模型设计（User / Role / UserRole）
- 用户表 t_user
  - 关键字段：id、username（唯一）、password、nickname、avatar、phone、user_type、status、create_time、update_time、deleted、version
  - 索引：username、user_type
- 角色表 t_role
  - 关键字段：id、role_code、role_name、审计字段、逻辑删除、版本
- 用户角色关系表 t_user_role
  - 关键字段：id、user_id、role_id、审计字段、逻辑删除、版本

```mermaid
erDiagram
USER {
bigint id PK
string username UK
string password
string nickname
string avatar
string phone
string user_type
int status
datetime create_time
datetime update_time
int deleted
int version
}
ROLE {
bigint id PK
string role_code
string role_name
datetime create_time
datetime update_time
int deleted
int version
}
USER_ROLE {
bigint id PK
bigint user_id
bigint role_id
datetime create_time
datetime update_time
int deleted
int version
}
USER ||--o{ USER_ROLE : "拥有"
ROLE ||--o{ USER_ROLE : "被分配"
```

图表来源
- [init.sql:6-41](file://sql/init.sql#L6-L41)

章节来源
- [UserController.java:1-151](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L151)
- [init.sql:6-41](file://sql/init.sql#L6-L41)

### 用户 CRUD 业务逻辑与安全增强

**更新** 增强了安全机制，在公开API中自动脱敏敏感信息

- 列表查询：支持按昵称模糊查询，默认过滤已删除记录，返回分页结果
- 按 ID 查询：不存在时抛出业务异常，**自动将密码字段设置为null**
- 按用户名查询：服务层强制过滤已删除记录，**自动将密码字段设置为null**
- 内部用户名查询：新增的内部接口，返回包含密码的完整用户信息，仅用于服务间调用
- 创建用户：入参包含用户名、密码、昵称、手机号、用户类型；密码经 BCrypt 加密后落库；初始状态设为启用
- 更新用户：支持更新昵称、手机号、头像、状态；不存在则抛异常
- 删除用户：当前实现为物理删除（removeById），未走逻辑删除

```mermaid
flowchart TD
Start(["进入创建接口"]) --> Build["构建用户对象<br/>填充用户名/昵称/手机/类型"]
Build --> Encrypt["密码加密(BCrypt)"]
Encrypt --> SetStatus["设置状态=启用"]
SetStatus --> Save["保存用户"]
Save --> Return["返回成功响应"]
SecCheck(["公开API安全检查"]) --> HidePwd["隐藏密码字段<br/>setPassword(null)"]
HidePwd --> SafeReturn["安全返回数据"]
```

图表来源
- [UserController.java:36-66](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L66)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)

章节来源
- [UserController.java:25-125](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L125)
- [UserServiceImpl.java:13-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L13-L19)

### RBAC 权限模型设计与实现
- 模型层面
  - 角色表与用户角色关系表已就绪，具备实现 RBAC 的数据基础
- 实现现状
  - 当前用户服务未提供角色与权限相关的 Service/Controller
  - 认证服务在登录时仅校验用户名与密码，未进行角色/权限校验
- 建议落地路径
  - 在用户服务新增角色管理接口与用户-角色分配接口
  - 在认证或网关层根据用户角色进行鉴权控制（可结合 Sa-Token 或自定义拦截器）

章节来源
- [init.sql:23-41](file://sql/init.sql#L23-L41)
- [AuthController.java:29-46](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L29-L46)

### 用户状态管理与数据完整性约束
- 状态管理
  - 用户状态字段 status：0 禁用、1 启用；创建时默认启用
- 数据完整性
  - 主键：雪花算法生成（ASSIGN_ID）
  - 逻辑删除：deleted 字段，查询时默认过滤已删除记录
  - 乐观锁：version 字段配合 MP 插件实现并发控制
  - 唯一性：username 唯一约束
  - 索引：username、user_type 提升查询性能

```mermaid
classDiagram
class BaseEntity {
+Long id
+LocalDateTime createTime
+LocalDateTime updateTime
+Integer deleted
+Integer version
}
class User {
+String username
+String password
+String nickname
+String avatar
+String phone
+String userType
+Integer status
}
class Role {
+String roleCode
+String roleName
}
class UserRole {
+Long userId
+Long roleId
}
User --|> BaseEntity
Role --|> BaseEntity
UserRole --|> BaseEntity
```

图表来源
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [UserController.java:1-151](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L151)
- [Role.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/Role.java#L1-L17)
- [UserRole.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/UserRole.java#L1-L17)

章节来源
- [MyBatisPlusConfig.java:10-21](file://beast-user/src/main/java/com/campusbeast/user/config/MyBatisPlusConfig.java#L10-L21)
- [init.sql:6-21](file://sql/init.sql#L6-L21)

### API 接口与安全机制

**更新** 新增了安全增强的API设计和内部接口

#### 公开API接口（beast-user）
- GET /user/list?nickname=xxx：分页查询用户列表
- GET /user/{id}：按 ID 查询用户，**自动隐藏密码字段**
- GET /user/username/{username}：按用户名查询用户，**自动隐藏密码字段**
- POST /user：创建用户
- POST /user/register：用户注册
- PUT /user/{id}：更新用户
- DELETE /user/{id}：删除用户

#### 内部API接口（beast-user）
- GET /user/internal/username/{username}：内部服务调用接口，返回包含密码的完整用户信息

#### 认证接口（beast-auth）
- POST /auth/login：用户名+密码登录，返回令牌
- POST /auth/register：用户注册并自动登录
- POST /auth/logout：退出登录
- GET /auth/info：获取当前用户信息，**自动脱敏密码字段**

```mermaid
sequenceDiagram
participant C as "客户端"
participant U as "用户服务(UserController)"
participant S as "用户服务(UserService)"
participant M as "UserMapper"
participant D as "数据库"
C->>U : "GET /user/list?nickname=xx"
U->>S : "page(page, wrapper)"
S->>M : "执行分页查询"
M->>D : "SELECT ... WHERE deleted=0"
D-->>M : "结果集"
M-->>S : "Page<User>"
S-->>U : "Page<User>"
U->>U : "检查敏感字段"
U->>U : "隐藏密码字段"
U-->>C : "R.success(Page)"
```

图表来源
- [UserController.java:25-54](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L54)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [UserMapper.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java#L1-L10)

章节来源
- [UserController.java:15-125](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L15-L125)
- [AuthController.java:29-85](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L29-L85)

### 安全机制设计

**新增** 详细的安全机制说明

#### 数据脱敏策略
- **公开API脱敏**：所有对外暴露的用户信息查询接口自动将密码字段设置为null
- **内部API保留**：内部服务间调用的接口保留完整的用户信息，包括密码字段
- **认证流程脱敏**：认证服务在返回用户信息时主动移除密码字段

#### 服务间调用安全
- **专用内部接口**：通过 `/internal/username/{username}` 端点提供服务间调用
- **Feign客户端配置**：认证服务通过专门的Feign客户端调用内部接口
- **职责分离**：公开接口负责数据脱敏，内部接口负责提供完整数据

```mermaid
flowchart TD
PublicAPI["公开API<br/>/user/{id}, /user/username/{username}"] --> SecurityCheck["安全检查"]
SecurityCheck --> HidePassword["隐藏密码字段<br/>setPassword(null)"]
HidePassword --> SafeResponse["安全响应"]
InternalAPI["内部API<br/>/user/internal/username/{username}"] --> FullData["返回完整数据<br/>包含密码字段"]
FullData --> ServiceCall["服务间调用"]
AuthFlow["认证流程"] --> InternalCall["调用内部接口"]
InternalCall --> PasswordVerify["密码验证"]
PasswordVerify --> TokenGenerate["生成令牌"]
```

图表来源
- [UserController.java:36-66](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L66)
- [UserFeignClient.java:18-19](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L18-L19)
- [AuthController.java:29-46](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L29-L46)

章节来源
- [UserController.java:36-66](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L66)
- [UserFeignClient.java:12-24](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L12-L24)
- [AuthController.java:29-85](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L29-L85)

## 依赖关系分析
- 模块内依赖
  - UserController 依赖 UserService，后者依赖 UserMapper
  - 实体继承 BaseEntity，复用通用字段
- 跨模块依赖
  - 认证服务通过 Feign 调用用户服务的内部接口获取用户信息
  - 公共模块提供统一响应体、异常、密码工具

```mermaid
graph LR
UC["UserController"] --> US["UserService"]
US --> UM["UserMapper"]
UC --> RESP["R<T>"]
UC --> EX["BusinessException"]
UC --> PU["PasswordUtil"]
U["User"] --> BE["BaseEntity"]
Rl["Role"] --> BE
UR["UserRole"] --> BE
Auth["AuthController"] --> Feign["UserFeignClient"]
Feign --> InternalAPI["内部接口"]
```

图表来源
- [UserController.java:1-151](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L151)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [UserMapper.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java#L1-L10)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)
- [AuthController.java:1-112](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L112)
- [UserFeignClient.java:1-25](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L1-L25)

章节来源
- [AuthController.java:1-112](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L112)

## 性能考虑
- 查询优化
  - 列表接口已使用分页，避免全表扫描
  - 建议在高频查询条件上建立合适索引（如 nickname 若频繁用于模糊匹配，需评估前缀索引或全文检索方案）
- 并发控制
  - 乐观锁（version）已启用，适合读多写少场景
- 连接池与缓存
  - 建议结合 Druid 监控 SQL 性能
  - 热点用户信息可引入 Redis 缓存，注意一致性策略
- 删除策略
  - 当前删除为物理删除，若需保留审计轨迹，建议改为逻辑删除并在所有查询中统一附加 deleted=0 条件
- **安全性能**
  - 数据脱敏操作开销极小，对整体性能影响可忽略不计
  - 内部接口减少不必要的数据传输，提升服务间调用效率

章节来源
- [MyBatisPlusConfig.java:10-21](file://beast-user/src/main/java/com/campusbeast/user/config/MyBatisPlusConfig.java#L10-L21)
- [UserController.java:25-34](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L34)

## 故障排查指南
- 常见错误
  - 404 用户不存在：按 ID/用户名查询时实体不存在会抛出业务异常
  - 401 用户名或密码错误：认证服务校验失败时抛出业务异常
  - 503 用户服务暂时不可用：Feign客户端熔断降级时的错误响应
- 定位步骤
  - 检查接口返回码与消息
  - 核对数据库中是否存在对应记录且未被逻辑删除
  - 确认密码是否经过相同算法加密存储
  - 验证内部接口和公开接口的正确调用
- 日志与追踪
  - 结合网关与服务日志定位链路
  - 使用 SkyWalking 等链路追踪工具辅助定位

章节来源
- [UserController.java:36-66](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L66)
- [AuthController.java:29-46](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L29-L46)
- [UserFeignClientFallback.java:12-24](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClientFallback.java#L12-L24)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)

## 结论
用户服务提供了完整的基础用户管理能力，并具备 RBAC 所需的数据模型基础。**最新的安全增强机制确保了敏感信息的保护**，通过公开API自动脱敏和内部接口安全调用的设计，有效防止了密码等敏感数据的泄露。当前认证流程已完成用户名与密码校验，但尚未实现基于角色的授权。建议优先完善角色与权限管理接口，并在认证或网关层接入鉴权逻辑，同时统一删除策略为逻辑删除以保障数据可追溯性。

## 附录

### 数据迁移策略
- 初始化脚本
  - 使用 sql/init.sql 创建数据库与表结构，并插入初始管理员账号
- 增量变更
  - 新增字段或索引时，编写独立迁移脚本，确保幂等与回滚方案
- 数据校验
  - 上线前后对比关键指标（行数、索引命中、慢查询）

章节来源
- [init.sql:1-41](file://sql/init.sql#L1-L41)

### 隐私保护与数据安全

**更新** 增强了隐私保护和数据安全机制

- **密码安全**
  - 使用 BCrypt 加密存储，避免明文传输与存储
  - 公开API自动隐藏密码字段，防止敏感信息泄露
- **敏感信息保护**
  - 手机号、头像等敏感字段在日志中脱敏处理
  - 认证服务返回用户信息时主动移除密码字段
- **传输安全**
  - 全站启用 HTTPS，网关层校验 Token
  - 内部接口限制服务间调用，减少安全风险
- **最小权限**
  - 遵循最小权限原则，按需授予角色与权限
  - 区分公开接口和内部接口的访问权限

章节来源
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [UserController.java:36-66](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L66)
- [AuthController.java:29-85](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L29-L85)
- [UserFeignClient.java:18-19](file://beast-api/src/main/java/com/campusbeast/api/feign/UserFeignClient.java#L18-L19)