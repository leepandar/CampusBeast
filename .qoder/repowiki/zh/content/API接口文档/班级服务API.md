# 班级服务API

<cite>
**本文引用的文件**
- [SchoolController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java)
- [ClassController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java)
- [SchoolService.java](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java)
- [ClassService.java](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java)
- [School.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java)
- [Grade.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Student.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [R.java](file://beast-common/src/main/java/com/campusbeast/common/response/R.java)
- [init.sql](file://sql/init.sql)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细接口说明](#详细接口说明)
6. [依赖关系分析](#依赖关系分析)
7. [性能与扩展建议](#性能与扩展建议)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：数据模型与约束](#附录数据模型与约束)

## 简介
本文件为“班级服务模块”的API接口文档，覆盖学校管理、年级管理、班级管理、学生管理等相关能力。重点说明以下方面：
- 学校-年级-班级的层级关系数据结构
- 每个接口的HTTP方法、URL路径、请求参数、响应格式与业务逻辑
- 完整的JSON请求/响应示例（字段定义）
- 班级神兽关联关系的数据结构
- 批量操作与复杂查询的使用方法（当前实现与扩展建议）
- 数据验证规则与业务约束

## 项目结构
班级服务模块位于 beast-class 子模块中，采用典型的 Controller-Service-Mapper-Entity 分层结构；通用响应体与基础实体在 beast-common 中提供。

```mermaid
graph TB
subgraph "beast-class"
SC["SchoolController"]
CC["ClassController"]
SS["SchoolService"]
CS["ClassService"]
E_S["School"]
E_G["Grade"]
E_C["Classs"]
E_ST["Student"]
end
subgraph "beast-common"
R["R<T> 统一响应"]
BE["BaseEntity 基础实体"]
end
SC --> SS
CC --> CS
SS --> E_S
CS --> E_C
E_S --> BE
E_G --> BE
E_C --> BE
E_ST --> BE
SC --> R
CC --> R
```

图表来源
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

章节来源
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

## 核心组件
- 控制器层
  - SchoolController：提供学校的分页列表、按ID查询、创建、更新、删除等接口
  - ClassController：提供班级的分页列表、按ID查询、创建等接口
- 服务层
  - SchoolService、ClassService：继承 MyBatis-Plus IService，复用通用CRUD能力
- 实体层
  - School、Grade、Classs、Student：均继承 BaseEntity，具备 id、createTime、updateTime、deleted、version 等公共字段
- 通用组件
  - R<T>：统一响应封装（code、message、data、timestamp）
  - BaseEntity：公共字段与自动填充策略

章节来源
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

## 架构总览
下图展示了从客户端到控制器的请求处理流程，以及控制器与服务层的调用关系。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SchoolController/ClassController"
participant Svc as "SchoolService/ClassService"
participant MP as "MyBatis-Plus"
participant DB as "数据库"
Client->>Ctrl : "发起HTTP请求"
Ctrl->>Ctrl : "参数校验/构建查询条件"
Ctrl->>Svc : "调用服务方法(page/getById/save/updateById/removeById)"
Svc->>MP : "执行持久化操作"
MP->>DB : "SQL执行"
DB-->>MP : "返回结果"
MP-->>Svc : "实体或分页对象"
Svc-->>Ctrl : "返回结果"
Ctrl-->>Client : "R<T> 统一响应"
```

图表来源
- [SchoolController.java:24-78](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L24-L78)
- [ClassController.java:25-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L25-L57)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)

## 详细接口说明

### 学校管理接口

#### 分页查询学校列表
- 方法：GET
- 路径：/school/list
- 查询参数
  - page：分页对象（由框架注入，包含页码、每页条数等）
  - schoolName：可选，模糊匹配学校名称
- 业务逻辑
  - 若传入 schoolName，则按学校名称模糊匹配
  - 默认过滤已删除记录（deleted=0）
  - 返回分页结果
- 成功响应示例
  - {
      "code": 200,
      "message": "success",
      "data": {
        "records": [
          {
            "id": 1,
            "schoolName": "阳光小学",
            "address": "北京市朝阳区阳光路100号",
            "logo": null,
            "status": 1,
            "createTime": "2024-01-01T00:00:00",
            "updateTime": "2024-01-01T00:00:00",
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
- 失败响应示例
  - {
      "code": 404,
      "message": "学校不存在",
      "data": null,
      "timestamp": 1710000000000
    }
- 参考实现
  - [SchoolController.java:24-33](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L24-L33)

#### 根据ID获取学校详情
- 方法：GET
- 路径：/school/{id}
- 路径参数
  - id：学校ID
- 业务逻辑
  - 若不存在则抛出业务异常（404）
- 成功响应示例
  - {
      "code": 200,
      "message": "success",
      "data": {
        "id": 1,
        "schoolName": "阳光小学",
        "address": "北京市朝阳区阳光路100号",
        "logo": null,
        "status": 1,
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0,
        "version": 0
      },
      "timestamp": 1710000000000
    }
- 失败响应示例
  - {
      "code": 404,
      "message": "学校不存在",
      "data": null,
      "timestamp": 1710000000000
    }
- 参考实现
  - [SchoolController.java:35-42](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L35-L42)

#### 创建学校
- 方法：POST
- 路径：/school
- 请求体（CreateRequest）
  - schoolName：必填，字符串
  - address：可选，字符串
  - logo：可选，字符串
- 业务逻辑
  - 校验通过后将 status 设置为启用（1），并保存
- 成功响应示例
  - {
      "code": 200,
      "message": "创建成功",
      "data": {
        "id": 100,
        "schoolName": "希望中学",
        "address": "北京市海淀区希望大街88号",
        "logo": null,
        "status": 1,
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0,
        "version": 0
      },
      "timestamp": 1710000000000
    }
- 失败响应示例（参数校验失败）
  - {
      "code": 400,
      "message": "学校名称不能为空",
      "data": null,
      "timestamp": 1710000000000
    }
- 参考实现
  - [SchoolController.java:44-53](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L44-L53)

#### 更新学校
- 方法：PUT
- 路径：/school/{id}
- 路径参数
  - id：学校ID
- 请求体（UpdateRequest）
  - schoolName：可选
  - address：可选
  - logo：可选
- 业务逻辑
  - 若学校不存在则抛出业务异常（404）
  - 仅更新非空字段
- 成功响应示例
  - {
      "code": 200,
      "message": "更新成功",
      "data": {
        "id": 1,
        "schoolName": "阳光小学(新)",
        "address": "北京市朝阳区阳光路100号",
        "logo": null,
        "status": 1,
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0,
        "version": 0
      },
      "timestamp": 1710000000000
    }
- 失败响应示例
  - {
      "code": 404,
      "message": "学校不存在",
      "data": null,
      "timestamp": 1710000000000
    }
- 参考实现
  - [SchoolController.java:55-72](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L55-L72)

#### 删除学校
- 方法：DELETE
- 路径：/school/{id}
- 路径参数
  - id：学校ID
- 业务逻辑
  - 直接移除（物理删除）
- 成功响应示例
  - {
      "code": 200,
      "message": "删除成功",
      "data": null,
      "timestamp": 1710000000000
    }
- 参考实现
  - [SchoolController.java:74-78](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L74-L78)

章节来源
- [SchoolController.java:24-78](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L24-L78)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

### 年级管理接口
- 现状说明
  - 当前代码仓库未提供年级的Controller接口
  - 年级实体 Grade 存在，且数据库表 t_grade 已定义
- 建议接口设计（概念性）
  - GET /grade/list：支持 schoolId、gradeName 分页查询
  - GET /grade/{id}：按ID查询
  - POST /grade：创建年级（schoolId、gradeName）
  - PUT /grade/{id}：更新年级
  - DELETE /grade/{id}：删除年级
- 注意
  - 上述接口为概念性设计，便于后续扩展；如需实现，可参照学校/班级接口风格新增 Controller 与 Service

[本节为概念性内容，不直接分析具体文件]

### 班级管理接口

#### 分页查询班级列表
- 方法：GET
- 路径：/class/list
- 查询参数
  - page：分页对象
  - schoolId：可选，按学校筛选
  - gradeId：可选，按年级筛选
- 业务逻辑
  - 根据 schoolId、gradeId 动态拼接等值条件
  - 默认过滤已删除记录（deleted=0）
- 成功响应示例
  - {
      "code": 200,
      "message": "success",
      "data": {
        "records": [
          {
            "id": 1,
            "schoolId": 1,
            "gradeId": 1,
            "className": "一年级一班",
            "teacherId": null,
            "beastId": null,
            "createTime": "2024-01-01T00:00:00",
            "updateTime": "2024-01-01T00:00:00",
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
- 参考实现
  - [ClassController.java:25-37](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L25-L37)

#### 根据ID获取班级详情
- 方法：GET
- 路径：/class/{id}
- 路径参数
  - id：班级ID
- 业务逻辑
  - 若不存在则抛出业务异常（404）
- 成功响应示例
  - {
      "code": 200,
      "message": "success",
      "data": {
        "id": 1,
        "schoolId": 1,
        "gradeId": 1,
        "className": "一年级一班",
        "teacherId": null,
        "beastId": null,
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0,
        "version": 0
      },
      "timestamp": 1710000000000
    }
- 失败响应示例
  - {
      "code": 404,
      "message": "班级不存在",
      "data": null,
      "timestamp": 1710000000000
    }
- 参考实现
  - [ClassController.java:39-46](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L39-L46)

#### 创建班级
- 方法：POST
- 路径：/class
- 请求体（CreateRequest）
  - schoolId：必填，长整型
  - gradeId：必填，长整型
  - className：必填，字符串
  - teacherId：可选，长整型
- 业务逻辑
  - 校验通过后保存班级信息
- 成功响应示例
  - {
      "code": 200,
      "message": "创建成功",
      "data": {
        "id": 100,
        "schoolId": 1,
        "gradeId": 1,
        "className": "一年级三班",
        "teacherId": null,
        "beastId": null,
        "createTime": "2024-01-01T00:00:00",
        "updateTime": "2024-01-01T00:00:00",
        "deleted": 0,
        "version": 0
      },
      "timestamp": 1710000000000
    }
- 失败响应示例（参数校验失败）
  - {
      "code": 400,
      "message": "学校ID不能为空",
      "data": null,
      "timestamp": 1710000000000
    }
- 参考实现
  - [ClassController.java:48-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L48-L57)

章节来源
- [ClassController.java:25-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L25-L57)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

### 学生管理接口
- 现状说明
  - 当前代码仓库未提供学生的Controller接口
  - 学生实体 Student 存在，且数据库表 t_student 已定义
- 建议接口设计（概念性）
  - GET /student/list：支持 classId、studentNo、studentName 分页查询
  - GET /student/{id}：按ID查询
  - POST /student：创建学生（userId、classId、studentName、studentNo）
  - PUT /student/{id}：更新学生
  - DELETE /student/{id}：删除学生
- 注意
  - 上述接口为概念性设计，便于后续扩展；如需实现，可参照现有接口风格新增 Controller 与 Service

[本节为概念性内容，不直接分析具体文件]

### 班级神兽关联关系
- 数据结构
  - 班级实体 Classs 包含字段 beastId，用于关联神兽
  - 神兽实体 Beast 包含字段 classId，表示所属班级
  - 二者形成一对多关系：一个班级对应一只神兽（当前设计）
- 数据库索引
  - t_class.beast_id 与 t_beast.class_id 均有索引，利于查询与关联
- 使用建议
  - 创建班级时可指定 beastId
  - 创建神兽时指定 classId
  - 查询班级详情时可联动返回神兽信息（可在Service层扩展）

章节来源
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [init.sql:78-98](file://sql/init.sql#L78-L98)

## 依赖关系分析
- 控制器依赖服务层，服务层基于 MyBatis-Plus 的 IService 提供通用CRUD
- 实体均继承 BaseEntity，获得统一的审计字段与乐观锁版本控制
- 统一响应体 R<T> 贯穿所有接口返回

```mermaid
classDiagram
class SchoolController {
+list(page, schoolName)
+getById(id)
+create(request)
+update(id, request)
+delete(id)
}
class ClassController {
+list(page, schoolId, gradeId)
+getById(id)
+create(request)
}
class SchoolService
class ClassService
class School
class Classs
class BaseEntity
class R~T~
SchoolController --> SchoolService : "调用"
ClassController --> ClassService : "调用"
SchoolService --> School : "操作"
ClassService --> Classs : "操作"
School --|> BaseEntity
Classs --|> BaseEntity
SchoolController --> R~T~ : "返回"
ClassController --> R~T~ : "返回"
```

图表来源
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

章节来源
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

## 性能与扩展建议
- 分页查询
  - 当前使用 MyBatis-Plus 分页插件，建议在高频查询场景下确保常用过滤字段有索引（如 school_name、school_id、grade_id、class_id）
- 查询优化
  - 对模糊查询 schoolName 建议使用前缀匹配或全文检索以提升性能
- 扩展点
  - 年级与学生接口可按现有模式补充
  - 班级神兽联动查询可在 Service 层增加聚合返回

[本节为通用建议，不直接分析具体文件]

## 故障排查指南
- 常见错误码
  - 200：成功
  - 400：参数校验失败
  - 401：未认证
  - 403：无权限
  - 404：资源不存在
  - 500：服务器内部错误
- 定位步骤
  - 检查请求参数是否符合校验规则（@NotBlank/@NotNull）
  - 确认路径参数是否存在（如 /{id}）
  - 查看日志中的异常堆栈与错误消息
  - 核对数据库中 deleted 状态与数据是否被逻辑删除

章节来源
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

## 结论
班级服务模块已实现学校与班级的核心管理能力，并提供统一的响应结构与分页查询能力。年级与学生接口尚未实现，但实体与表结构已就绪，可按相同模式快速扩展。班级与神兽的关联通过外键字段建立，便于后续联动查询与业务扩展。

[本节为总结性内容，不直接分析具体文件]

## 附录：数据模型与约束

### 实体字段定义（含公共字段）
- 学校 School
  - 字段：id、schoolName、address、logo、status、createTime、updateTime、deleted、version
- 年级 Grade
  - 字段：id、schoolId、gradeName、createTime、updateTime、deleted、version
- 班级 Classs
  - 字段：id、schoolId、gradeId、className、teacherId、beastId、createTime、updateTime、deleted、version
- 学生 Student
  - 字段：id、userId、classId、studentName、studentNo、score、createTime、updateTime、deleted、version
- 神兽 Beast（关联班级）
  - 字段：id、classId、name、species、stage、level、exp、energy、health、happiness、affinity、avatar、createTime、updateTime、deleted、version

章节来源
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [init.sql:22-98](file://sql/init.sql#L22-L98)

### 层级关系图（学校-年级-班级）
```mermaid
erDiagram
SCHOOL ||--o{ GRADE : "拥有"
GRADE ||--o{ CLASS : "包含"
CLASS ||--o{ STUDENT : "包含"
CLASS ||--|| BEAST : "关联"
```

图表来源
- [init.sql:22-98](file://sql/init.sql#L22-L98)

### 数据验证规则与业务约束
- 学校
  - 创建：schoolName 必填
  - 更新：仅更新非空字段
  - 删除：物理删除
- 班级
  - 创建：schoolId、gradeId、className 必填；teacherId 可选
  - 查询：支持按 schoolId、gradeId 过滤
- 通用
  - 分页查询默认过滤 deleted=0
  - 统一响应体包含 code、message、data、timestamp

章节来源
- [SchoolController.java:44-72](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L44-L72)
- [ClassController.java:48-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L48-L57)
- [R.java:1-60](file://beast-common/src/main/java/com/campusbeast/common/response/R.java#L1-L60)

### 批量操作与复杂查询
- 现状
  - 当前未提供批量创建/更新/删除接口
  - 复杂查询以分页+条件过滤为主
- 建议
  - 批量创建：POST /school/batch、POST /class/batch
  - 批量更新：PUT /school/batch、PUT /class/batch
  - 批量删除：DELETE /school/batch、DELETE /class/batch
  - 复杂查询：支持多条件组合、排序、导出等

[本节为概念性内容，不直接分析具体文件]