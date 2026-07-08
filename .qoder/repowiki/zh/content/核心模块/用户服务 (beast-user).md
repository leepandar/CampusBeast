# 用户服务 (beast-user)

<cite>
**本文引用的文件**   
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [Role.java](file://beast-user/src/main/java/com/campusbeast/user/entity/Role.java)
- [UserRole.java](file://beast-user/src/main/java/com/campusbeast/user/entity/UserRole.java)
- [UserService.java](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java)
- [UserServiceImpl.java](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java)
- [UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)
- [UserMapper.java](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [BusinessException.java](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java)
- [MyBatisPlusConfig.java](file://beast-user/src/main/java/com/campusbeast/user/config/MyBatisPlusConfig.java)
- [AuthController.java](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java)
- [init.sql](file://sql/init.sql)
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
- [UserController.java:1-119](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L119)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [UserMapper.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java#L1-L10)
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [Role.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/Role.java#L1-L17)
- [UserRole.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/UserRole.java#L1-L17)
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
  - UserController：提供分页列表、按 ID/用户名查询、创建、更新、删除等接口
- 公共能力
  - BaseEntity：统一主键、时间戳、逻辑删除、乐观锁字段
  - PasswordUtil：BCrypt 加解密校验
  - R<T>：统一响应体
  - BusinessException：业务异常封装

章节来源
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [Role.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/Role.java#L1-L17)
- [UserRole.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/UserRole.java#L1-L17)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [UserController.java:1-119](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L119)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)

## 架构总览
用户服务对外暴露 REST 接口，内部通过 MyBatis-Plus 访问 MySQL；认证流程由认证服务（beast-auth）调用用户服务的 Feign 客户端完成。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Gateway as "网关"
participant Auth as "认证服务(AuthController)"
participant UserSvc as "用户服务(UserController)"
participant DB as "数据库"
Client->>Gateway : "POST /auth/login"
Gateway->>Auth : "转发登录请求"
Auth->>UserSvc : "Feign 获取用户信息(用户名)"
UserSvc-->>Auth : "返回用户数据"
Auth->>Auth : "校验密码(BCrypt)"
Auth-->>Client : "返回令牌"
```

图表来源
- [AuthController.java:1-61](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L61)
- [UserController.java:1-119](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L119)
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
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [Role.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/Role.java#L1-L17)
- [UserRole.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/UserRole.java#L1-L17)
- [init.sql:6-41](file://sql/init.sql#L6-L41)

### 用户 CRUD 业务逻辑
- 列表查询：支持按昵称模糊查询，默认过滤已删除记录，返回分页结果
- 按 ID 查询：不存在时抛出业务异常
- 按用户名查询：服务层强制过滤已删除记录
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
```

图表来源
- [UserController.java:54-65](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L54-L65)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)

章节来源
- [UserController.java:25-93](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L93)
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
- [AuthController.java:27-44](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L44)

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
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [Role.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/Role.java#L1-L17)
- [UserRole.java:1-17](file://beast-user/src/main/java/com/campusbeast/user/entity/UserRole.java#L1-L17)

章节来源
- [MyBatisPlusConfig.java:10-21](file://beast-user/src/main/java/com/campusbeast/user/config/MyBatisPlusConfig.java#L10-L21)
- [init.sql:6-21](file://sql/init.sql#L6-L21)

### API 接口与集成方式
- 用户管理接口（beast-user）
  - GET /user/list?nickname=xxx：分页查询用户列表
  - GET /user/{id}：按 ID 查询用户
  - GET /user/username/{username}：按用户名查询用户
  - POST /user：创建用户
  - PUT /user/{id}：更新用户
  - DELETE /user/{id}：删除用户
- 认证接口（beast-auth）
  - POST /auth/login：用户名+密码登录，返回令牌
  - POST /auth/logout：退出登录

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
U-->>C : "R.success(Page)"
```

图表来源
- [UserController.java:25-34](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L34)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [UserMapper.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java#L1-L10)

章节来源
- [UserController.java:15-93](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L15-L93)
- [AuthController.java:27-50](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L50)

## 依赖关系分析
- 模块内依赖
  - UserController 依赖 UserService，后者依赖 UserMapper
  - 实体继承 BaseEntity，复用通用字段
- 跨模块依赖
  - 认证服务通过 Feign 调用用户服务获取用户信息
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
```

图表来源
- [UserController.java:1-119](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L119)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [UserMapper.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/mapper/UserMapper.java#L1-L10)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)

章节来源
- [AuthController.java:1-61](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L1-L61)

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

章节来源
- [MyBatisPlusConfig.java:10-21](file://beast-user/src/main/java/com/campusbeast/user/config/MyBatisPlusConfig.java#L10-L21)
- [UserController.java:25-34](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L34)

## 故障排查指南
- 常见错误
  - 404 用户不存在：按 ID/用户名查询时实体不存在会抛出业务异常
  - 401 用户名或密码错误：认证服务校验失败时抛出业务异常
- 定位步骤
  - 检查接口返回码与消息
  - 核对数据库中是否存在对应记录且未被逻辑删除
  - 确认密码是否经过相同算法加密存储
- 日志与追踪
  - 结合网关与服务日志定位链路
  - 使用 SkyWalking 等链路追踪工具辅助定位

章节来源
- [UserController.java:36-52](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L52)
- [AuthController.java:27-44](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L44)
- [BusinessException.java:1-25](file://beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java#L1-L25)

## 结论
用户服务提供了完整的基础用户管理能力，并具备 RBAC 所需的数据模型基础。当前认证流程已完成用户名与密码校验，但尚未实现基于角色的授权。建议优先完善角色与权限管理接口，并在认证或网关层接入鉴权逻辑，同时统一删除策略为逻辑删除以保障数据可追溯性。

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
- 密码安全
  - 使用 BCrypt 加密存储，避免明文传输与存储
- 敏感信息
  - 手机号、头像等敏感字段在日志中脱敏处理
- 传输安全
  - 全站启用 HTTPS，网关层校验 Token
- 最小权限
  - 遵循最小权限原则，按需授予角色与权限

章节来源
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)
- [AuthController.java:27-44](file://beast-auth/src/main/java/com/campusbeast/auth/controller/AuthController.java#L27-L44)