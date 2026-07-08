# 用户服务API

<cite>
**本文引用的文件**   
- [UserController.java](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java)
- [UserService.java](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java)
- [UserServiceImpl.java](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java)
- [User.java](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [GlobalExceptionHandler.java](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java)
- [PasswordUtil.java](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [接口详细文档](#接口详细文档)
6. [依赖关系分析](#依赖关系分析)
7. [性能与分页说明](#性能与分页说明)
8. [错误处理与异常响应](#错误处理与异常响应)
9. [结论](#结论)

## 简介
本文件为用户服务模块的RESTful API接口文档，覆盖用户列表查询、用户详情获取（按ID和用户名）、用户注册、用户信息更新和用户删除等能力。文档包含每个接口的HTTP方法、URL路径、请求参数、响应格式、状态码、业务含义以及完整的请求/响应JSON示例，并说明分页查询的参数配置与返回格式。

## 项目结构
用户服务位于beast-user模块，对外暴露以“/user”为前缀的REST接口；通用响应体、全局异常处理、密码工具等位于beast-common模块。

```mermaid
graph TB
subgraph "用户服务(beast-user)"
UC["UserController"]
USI["UserServiceImpl"]
U["User实体"]
BE["BaseEntity基类"]
end
subgraph "通用模块(beast-common)"
R["统一响应体 R<T>"]
GHE["全局异常处理器 GlobalExceptionHandler"]
PU["密码工具 PasswordUtil"]
end
UC --> USI
USI --> U
U --> BE
UC --> R
UC --> PU
GHE --> R
```

图表来源
- [UserController.java:1-119](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L119)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)

章节来源
- [UserController.java:1-119](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L119)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)

## 核心组件
- 控制器：提供用户管理相关REST接口，负责参数校验、调用服务层、封装统一响应。
- 服务层：继承MyBatis-Plus IService，扩展按用户名查询逻辑。
- 实体模型：用户实体继承基础实体，包含通用字段（如id、创建时间、更新时间、逻辑删除标记、版本号）。
- 统一响应：所有接口返回统一的R<T>结构，包含code、message、data、timestamp。
- 全局异常：捕获业务异常、参数校验异常、非法参数异常及系统异常，统一转换为R<T>响应。
- 密码工具：使用BCrypt对用户密码进行加密存储。

章节来源
- [UserController.java:1-119](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L1-L119)
- [UserService.java:1-10](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L1-L10)
- [UserServiceImpl.java:1-21](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L1-L21)
- [User.java:1-27](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L1-L27)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)
- [GlobalExceptionHandler.java:1-48](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L1-L48)
- [PasswordUtil.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L1-L17)

## 架构总览
以下序列图展示“用户注册”的典型调用链：客户端发起POST请求，控制器接收并校验参数，调用服务层保存用户，最终返回统一响应。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Controller as "UserController"
participant Service as "UserServiceImpl"
participant Util as "PasswordUtil"
participant Resp as "R<T>"
Client->>Controller : POST /user (CreateRequest)
Controller->>Controller : 参数校验(@Validated)
Controller->>Util : encrypt(明文密码)
Util-->>Controller : 密文密码
Controller->>Service : save(构造User对象)
Service-->>Controller : 持久化结果
Controller->>Resp : success("创建成功", user)
Resp-->>Client : {code,message,data,timestamp}
```

图表来源
- [UserController.java:54-65](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L54-L65)
- [PasswordUtil.java:9-11](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L9-L11)
- [R.java:24-34](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L24-L34)

## 接口详细文档

### 公共约定
- 基础路径：/user
- 统一响应体：R<T>，包含字段 code、message、data、timestamp
- 分页：使用MyBatis-Plus Page对象作为入参，返回Page<User>数据

章节来源
- [UserController.java:15-16](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L15-L16)
- [R.java:12-22](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L12-L22)

---

### 1. 用户列表查询
- 方法与路径：GET /user/list
- 查询参数：
  - page：分页对象（由框架注入），包含当前页、每页条数等
  - nickname：可选，模糊匹配昵称
- 业务规则：仅返回未删除的用户（deleted=0）
- 成功响应：
  - HTTP状态码：200
  - 响应体：R<Page<User>>
  - data字段类型：Page<User>，包含记录集合与分页元信息
- 失败响应：
  - 参数校验失败：400，R.badRequest(message)
  - 系统异常：500，R.error(message)

请求示例
- URL：GET /user/list?page.current=1&page.size=10&nickname=张
- 请求头：Content-Type: application/json

响应示例
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [
      {
        "id": 1234567890123456789,
        "username": "zhangsan",
        "nickname": "张三",
        "avatar": "",
        "phone": "13800001111",
        "userType": "student",
        "status": 1,
        "createTime": "2025-01-01T00:00:00",
        "updateTime": "2025-01-01T00:00:00",
        "deleted": 0,
        "version": 0
      }
    ],
    "total": 1,
    "size": 10,
    "current": 1,
    "pages": 1
  },
  "timestamp": 1710000000000
}

字段说明
- Page<User>常用字段：records、total、size、current、pages
- User实体字段见后文“用户实体字段说明”

章节来源
- [UserController.java:25-34](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L34)
- [BaseEntity.java:15-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L15-L28)

---

### 2. 用户详情获取（按ID）
- 方法与路径：GET /user/{id}
- 路径参数：
  - id：用户ID（Long）
- 业务规则：若不存在则抛出业务异常
- 成功响应：
  - HTTP状态码：200
  - 响应体：R<User>
- 失败响应：
  - 用户不存在：404，R.error(404, "用户不存在")
  - 其他异常：按全局异常处理

请求示例
- URL：GET /user/1234567890123456789

响应示例
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1234567890123456789,
    "username": "zhangsan",
    "nickname": "张三",
    "avatar": "",
    "phone": "13800001111",
    "userType": "student",
    "status": 1,
    "createTime": "2025-01-01T00:00:00",
    "updateTime": "2025-01-01T00:00:00",
    "deleted": 0,
    "version": 0
  },
  "timestamp": 1710000000000
}

章节来源
- [UserController.java:36-43](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L43)
- [GlobalExceptionHandler.java:18-22](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L18-L22)

---

### 3. 用户详情获取（按用户名）
- 方法与路径：GET /user/username/{username}
- 路径参数：
  - username：用户名（String）
- 业务规则：仅返回未删除用户；不存在则抛出业务异常
- 成功响应：
  - HTTP状态码：200
  - 响应体：R<User>
- 失败响应：
  - 用户不存在：404，R.error(404, "用户不存在")

请求示例
- URL：GET /user/username/zhangsan

响应示例
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1234567890123456789,
    "username": "zhangsan",
    "nickname": "张三",
    "avatar": "",
    "phone": "13800001111",
    "userType": "student",
    "status": 1,
    "createTime": "2025-01-01T00:00:00",
    "updateTime": "2025-01-01T00:00:00",
    "deleted": 0,
    "version": 0
  },
  "timestamp": 1710000000000
}

章节来源
- [UserController.java:45-52](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L45-L52)
- [UserServiceImpl.java:14-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L14-L19)

---

### 4. 用户注册
- 方法与路径：POST /user
- 请求体：CreateRequest
  - 必填字段：
    - username：用户名（非空）
    - password：明文密码（非空，服务端将使用BCrypt加密存储）
    - nickname：昵称（非空）
  - 可选字段：
    - phone：手机号
    - userType：用户类型（字符串，例如 student、teacher、admin 等）
- 业务规则：
  - 新注册用户默认status=1（启用）
  - 密码通过PasswordUtil.encrypt加密后存储
- 成功响应：
  - HTTP状态码：200
  - 响应体：R<User>，data为新创建的用户对象
- 失败响应：
  - 参数校验失败：400，R.badRequest(拼接后的校验消息)
  - 系统异常：500，R.error("系统内部错误，请稍后重试")

请求示例
{
  "username": "zhangsan",
  "password": "123456",
  "nickname": "张三",
  "phone": "13800001111",
  "userType": "student"
}

响应示例
{
  "code": 200,
  "message": "创建成功",
  "data": {
    "id": 1234567890123456789,
    "username": "zhangsan",
    "nickname": "张三",
    "avatar": "",
    "phone": "13800001111",
    "userType": "student",
    "status": 1,
    "createTime": "2025-01-01T00:00:00",
    "updateTime": "2025-01-01T00:00:00",
    "deleted": 0,
    "version": 0
  },
  "timestamp": 1710000000000
}

章节来源
- [UserController.java:54-65](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L54-L65)
- [PasswordUtil.java:9-11](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L9-L11)
- [GlobalExceptionHandler.java:24-32](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L24-L32)

---

### 5. 用户信息更新
- 方法与路径：PUT /user/{id}
- 路径参数：
  - id：用户ID（Long）
- 请求体：UpdateRequest（全部可选）
  - nickname：昵称
  - phone：手机号
  - avatar：头像地址
  - status：状态（整数）
- 业务规则：
  - 若用户不存在，抛出业务异常
  - 仅更新传入的非空字段
- 成功响应：
  - HTTP状态码：200
  - 响应体：R<User>，data为更新后的用户对象
- 失败响应：
  - 用户不存在：404，R.error(404, "用户不存在")
  - 其他异常：按全局异常处理

请求示例
{
  "nickname": "张三丰",
  "phone": "13800002222",
  "avatar": "https://example.com/avatar.jpg",
  "status": 1
}

响应示例
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "id": 1234567890123456789,
    "username": "zhangsan",
    "nickname": "张三丰",
    "avatar": "https://example.com/avatar.jpg",
    "phone": "13800002222",
    "userType": "student",
    "status": 1,
    "createTime": "2025-01-01T00:00:00",
    "updateTime": "2025-01-01T00:00:00",
    "deleted": 0,
    "version": 0
  },
  "timestamp": 1710000000000
}

章节来源
- [UserController.java:67-87](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L67-L87)

---

### 6. 用户删除
- 方法与路径：DELETE /user/{id}
- 路径参数：
  - id：用户ID（Long）
- 业务规则：直接物理删除（removeById）
- 成功响应：
  - HTTP状态码：200
  - 响应体：R<Void>，message为“删除成功”
- 失败响应：
  - 系统异常：500，R.error("系统内部错误，请稍后重试")

请求示例
- URL：DELETE /user/1234567890123456789

响应示例
{
  "code": 200,
  "message": "删除成功",
  "data": null,
  "timestamp": 1710000000000
}

章节来源
- [UserController.java:89-93](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L89-L93)

---

### 用户实体字段说明
- 继承自BaseEntity的通用字段：
  - id：主键（雪花ID）
  - createTime：创建时间
  - updateTime：更新时间
  - deleted：逻辑删除标记（0表示未删除）
  - version：乐观锁版本号
- 用户特有字段：
  - username：用户名
  - password：密码（存储为BCrypt密文）
  - nickname：昵称
  - avatar：头像地址
  - phone：手机号
  - userType：用户类型（字符串，常见取值如 student、teacher、admin）
  - status：状态（整数，1表示启用）

章节来源
- [User.java:11-26](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L11-L26)
- [BaseEntity.java:15-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L15-L28)

---

### 分页查询参数配置与返回格式
- 入参：page（MyBatis-Plus Page对象），通常包含：
  - current：当前页码
  - size：每页条数
- 出参：Page<User>，常用字段：
  - records：记录集合
  - total：总记录数
  - size：每页大小
  - current：当前页
  - pages：总页数

章节来源
- [UserController.java:25-34](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L25-L34)

## 依赖关系分析
- UserController依赖UserService进行数据操作，并通过R封装响应、通过PasswordUtil加密密码。
- UserServiceImpl继承MyBatis-Plus IService，实现按用户名查询逻辑。
- User实体继承BaseEntity，复用通用审计与软删字段。
- GlobalExceptionHandler统一处理业务异常、参数校验异常、非法参数异常与系统异常，均返回R<T>。

```mermaid
classDiagram
class UserController {
+list(page, nickname) R~Page~
+getById(id) R~User~
+getByUsername(username) R~User~
+create(request) R~User~
+update(id, request) R~User~
+delete(id) R~Void~
}
class UserService {
<<interface>>
+getByUsername(username) User
}
class UserServiceImpl {
+getByUsername(username) User
}
class User {
+id
+username
+password
+nickname
+avatar
+phone
+userType
+status
}
class BaseEntity {
+id
+createTime
+updateTime
+deleted
+version
}
class R {
+code
+message
+data
+timestamp
}
class PasswordUtil {
+encrypt(raw) String
+matches(raw, encoded) boolean
}
UserController --> UserService : "调用"
UserServiceImpl ..|> UserService : "实现"
User --|> BaseEntity : "继承"
UserController --> R : "返回"
UserController --> PasswordUtil : "使用"
```

图表来源
- [UserController.java:15-93](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L15-L93)
- [UserService.java:6-9](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L6-L9)
- [UserServiceImpl.java:11-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L11-L19)
- [User.java:11-26](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L11-L26)
- [BaseEntity.java:15-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L15-L28)
- [R.java:12-22](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L12-L22)
- [PasswordUtil.java:9-15](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L9-L15)

章节来源
- [UserController.java:15-93](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L15-L93)
- [UserService.java:6-9](file://beast-user/src/main/java/com/campusbeast/user/service/UserService.java#L6-L9)
- [UserServiceImpl.java:11-19](file://beast-user/src/main/java/com/campusbeast/user/service/impl/UserServiceImpl.java#L11-L19)
- [User.java:11-26](file://beast-user/src/main/java/com/campusbeast/user/entity/User.java#L11-L26)
- [BaseEntity.java:15-28](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L15-L28)
- [R.java:12-22](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L12-L22)
- [PasswordUtil.java:9-15](file://beast-common/src/main/java/com/campusbeast/common/util/PasswordUtil.java#L9-L15)

## 性能与分页说明
- 列表查询支持分页，建议合理设置page.size以避免一次性返回过多数据。
- 列表查询对nickname进行模糊匹配，注意在大数据量场景下对索引的使用与查询性能影响。
- 用户详情查询按主键或用户名精确匹配，性能较好。
- 更新接口采用部分字段更新，减少不必要的数据传输。
- 删除接口为物理删除，请谨慎使用；如需保留历史可考虑改为逻辑删除。

[本节为通用指导，不直接分析具体文件]

## 错误处理与异常响应
- 业务异常：BusinessException(code, message)，统一返回R.error(code, message)
- 参数校验异常：MethodArgumentNotValidException，返回R.badRequest(拼接后的字段校验消息)
- 非法参数异常：IllegalArgumentException，返回R.badRequest(message)
- 系统异常：Exception，返回R.error("系统内部错误，请稍后重试")

```mermaid
flowchart TD
Start(["进入控制器"]) --> Validate["参数校验(@Validated)"]
Validate --> Valid{"校验通过?"}
Valid --> |否| ValidationErr["捕获 MethodArgumentNotValidException<br/>返回 R.badRequest(校验消息)"]
Valid --> |是| CallService["调用服务层"]
CallService --> BizError{"是否抛出 BusinessException?"}
BizError --> |是| BusinessErr["捕获 BusinessException<br/>返回 R.error(code, message)"]
BizError --> |否| Success["返回 R.success(...)"]
CallService --> SystemErr{"是否抛出系统异常?"}
SystemErr --> |是| SystemErrResp["捕获 Exception<br/>返回 R.error('系统内部错误')"]
SystemErr --> |否| End(["结束"])
ValidationErr --> End
BusinessErr --> End
Success --> End
SystemErrResp --> End
```

图表来源
- [GlobalExceptionHandler.java:18-46](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L18-L46)
- [UserController.java:54-65](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L54-L65)

章节来源
- [GlobalExceptionHandler.java:18-46](file://beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java#L18-L46)
- [UserController.java:36-43](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L36-L43)
- [UserController.java:45-52](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L45-L52)
- [UserController.java:67-87](file://beast-user/src/main/java/com/campusbeast/user/controller/UserController.java#L67-L87)

## 结论
用户服务提供了完整的用户管理REST接口，涵盖增删改查与分页查询，统一响应体与全局异常处理保证了接口的一致性与健壮性。建议在后续迭代中补充登录认证、权限控制、唯一性校验（如用户名重复）以及更完善的错误码体系，以提升安全性与可维护性。