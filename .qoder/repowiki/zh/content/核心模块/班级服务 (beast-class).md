# 班级服务 (beast-class)

<cite>
**本文引用的文件**   
- [ClassController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java)
- [SchoolController.java](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java)
- [ClassService.java](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java)
- [ClassServiceImpl.java](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/ClassServiceImpl.java)
- [SchoolService.java](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java)
- [SchoolServiceImpl.java](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/SchoolServiceImpl.java)
- [ClassMapper.java](file://beast-class/src/main/java/com/campusbeast/classs/mapper/ClassMapper.java)
- [SchoolMapper.java](file://beast-class/src/main/java/com/campusbeast/classs/mapper/SchoolMapper.java)
- [Classs.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java)
- [Grade.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java)
- [School.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java)
- [Student.java](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java)
- [init.sql](file://sql/init.sql)
- [README.md](file://README.md)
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
本文件为 CampusBeast 的“班级服务（beast-class）”技术文档，聚焦学校-年级-班级的层级数据模型与关系映射、班级管理、学生信息维护、班主任分配、班级神兽关联机制与一致性保障、统计分析能力、API 使用示例与批量操作建议、数据迁移方案、性能优化策略以及权限控制与访问限制。

## 项目结构
beast-class 模块采用典型的分层架构：控制器层暴露 REST API，服务层封装业务逻辑，持久层基于 MyBatis-Plus 的 Mapper 接口对接数据库，实体类对应表结构。

```mermaid
graph TB
subgraph "beast-class 模块"
CC["ClassController<br/>班级控制器"] --> CS["ClassService<br/>班级服务接口"]
CS --> CSI["ClassServiceImpl<br/>班级服务实现"]
CSI --> CM["ClassMapper<br/>班级数据访问"]
SC["SchoolController<br/>学校控制器"] --> SS["SchoolService<br/>学校服务接口"]
SS --> SSI["SchoolServiceImpl<br/>学校服务实现"]
SSI --> SM["SchoolMapper<br/>学校数据访问"]
E1["Classs 实体"] --> CM
E2["School 实体"] --> SM
E3["Grade 实体"] -.->|"跨表关系"| E1
E4["Student 实体"] -.->|"跨表关系"| E1
end
DB["MySQL 数据库"]
CM --> DB
SM --> DB
```

图表来源
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)
- [ClassServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/ClassServiceImpl.java#L1-L12)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [SchoolServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/SchoolServiceImpl.java#L1-L12)
- [ClassMapper.java:1-10](file://beast-class/src/main/java/com/campusbeast/classs/mapper/ClassMapper.java#L1-L10)
- [SchoolMapper.java:1-10](file://beast-class/src/main/java/com/campusbeast/classs/mapper/SchoolMapper.java#L1-L10)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)

章节来源
- [README.md:57-77](file://README.md#L57-L77)

## 核心组件
- 控制器层
  - ClassController：提供班级列表查询、按 ID 获取、创建等接口；支持分页与条件过滤（学校、年级），并统一返回 R 包装对象。
  - SchoolController：提供学校列表查询、按 ID 获取、创建、更新、删除等接口；支持模糊搜索与分页。
- 服务层
  - ClassService / ClassServiceImpl：继承 IService，复用 MyBatis-Plus 通用 CRUD 能力。
  - SchoolService / SchoolServiceImpl：同上。
- 持久层
  - ClassMapper / SchoolMapper：继承 BaseMapper，提供基础 SQL 操作。
- 实体层
  - Classs、School、Grade、Student：分别对应 t_class、t_school、t_grade、t_student 表，包含组织层级与关联字段。

章节来源
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)
- [ClassServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/ClassServiceImpl.java#L1-L12)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [SchoolServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/SchoolServiceImpl.java#L1-L12)
- [ClassMapper.java:1-10](file://beast-class/src/main/java/com/campusbeast/classs/mapper/ClassMapper.java#L1-L10)
- [SchoolMapper.java:1-10](file://beast-class/src/main/java/com/campusbeast/classs/mapper/SchoolMapper.java#L1-L10)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)

## 架构总览
beast-class 作为微服务之一，对外暴露 REST API，通过 MyBatis-Plus 访问 MySQL。当前版本未直接集成 Feign 调用其他服务，但可通过扩展 Service 层进行跨服务协作。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Gateway as "网关(可选)"
participant ClassCtrl as "ClassController"
participant ClassSvc as "ClassServiceImpl"
participant ClassMap as "ClassMapper"
participant DB as "MySQL"
Client->>Gateway : "HTTP 请求"
Gateway-->>ClassCtrl : "转发到 /class/*"
ClassCtrl->>ClassSvc : "page()/save()"
ClassSvc->>ClassMap : "执行 SQL"
ClassMap->>DB : "读写 t_class/t_school 等"
DB-->>ClassMap : "结果集"
ClassMap-->>ClassSvc : "实体对象"
ClassSvc-->>ClassCtrl : "业务结果"
ClassCtrl-->>Client : "R 响应体"
```

图表来源
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [ClassServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/ClassServiceImpl.java#L1-L12)
- [ClassMapper.java:1-10](file://beast-class/src/main/java/com/campusbeast/classs/mapper/ClassMapper.java#L1-L10)
- [init.sql:68-81](file://sql/init.sql#L68-L81)

## 详细组件分析

### 数据模型与关系映射（学校-年级-班级-学生）
- 学校（t_school）：存储学校基本信息与状态。
- 年级（t_grade）：归属学校（school_id）。
- 班级（t_class）：归属学校（school_id）、年级（grade_id），可关联班主任（teacher_id）与班级神兽（beast_id）。
- 学生（t_student）：归属班级（class_id），关联用户（user_id），记录学号与积分。

```mermaid
erDiagram
SCHOOL {
bigint id PK
string school_name
string address
string logo
int status
datetime create_time
datetime update_time
int deleted
int version
}
GRADE {
bigint id PK
bigint school_id FK
string grade_name
datetime create_time
datetime update_time
int deleted
int version
}
CLASS {
bigint id PK
bigint school_id FK
bigint grade_id FK
string class_name
bigint teacher_id
bigint beast_id
datetime create_time
datetime update_time
int deleted
int version
}
STUDENT {
bigint id PK
bigint user_id FK
bigint class_id FK
string student_name
string student_no
int score
datetime create_time
datetime update_time
int deleted
int version
}
SCHOOL ||--o{ GRADE : "拥有"
SCHOOL ||--o{ CLASS : "拥有"
GRADE ||--o{ CLASS : "包含"
CLASS ||--o{ STUDENT : "包含"
```

图表来源
- [init.sql:44-96](file://sql/init.sql#L44-L96)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)

章节来源
- [init.sql:44-96](file://sql/init.sql#L44-L96)
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)

### 班级管理（CRUD 与查询）
- 列表查询：支持按学校、年级筛选，默认过滤已删除记录，返回分页结果。
- 详情查询：按 ID 获取班级，不存在时抛出业务异常。
- 创建：校验必填字段后保存班级实体。

```mermaid
flowchart TD
Start(["进入 /class/list"]) --> BuildWrapper["构建查询条件<br/>schoolId? / gradeId? / deleted=0"]
BuildWrapper --> PageQuery["调用 service.page() 分页查询"]
PageQuery --> Return["返回 R.success(分页结果)"]
```

图表来源
- [ClassController.java:25-37](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L25-L37)
- [ClassServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/ClassServiceImpl.java#L1-L12)

章节来源
- [ClassController.java:25-37](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L25-L37)
- [ClassServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/ClassServiceImpl.java#L1-L12)

### 学生信息维护
- 学生表包含用户ID、班级ID、姓名、学号、积分等字段，并提供索引以优化查询。
- 当前模块未提供学生管理控制器，可在后续扩展 StudentController 与 StudentService。

章节来源
- [init.sql:83-96](file://sql/init.sql#L83-L96)

### 班主任分配
- 班级实体包含 teacherId 字段，用于标识班主任。
- 当前创建接口允许传入 teacherId，但未做有效性校验（如教师是否存在、是否属于该学校）。建议在 Service 层增加前置校验与事务保护。

章节来源
- [Classs.java:19-19](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L19-L19)
- [ClassController.java:48-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L48-L57)

### 班级神兽关联机制与一致性保证
- 班级表包含 beastId 字段，表示班级神兽；同时存在独立的神兽表（t_beast）并通过 class_id 与班级建立一对多关系。
- 一致性建议：
  - 在创建班级时，若指定 beastId，需校验该神兽属于同一班级或允许跨班共享的策略。
  - 在删除班级时，级联处理神兽及其成长日志，避免孤儿数据。
  - 引入分布式事务或本地事务+补偿机制，确保班级与神兽数据的最终一致。

```mermaid
sequenceDiagram
participant Admin as "管理员"
participant ClassCtrl as "ClassController"
participant ClassSvc as "ClassServiceImpl"
participant PetSvc as "PetFeignClient(可扩展)"
participant DB as "MySQL"
Admin->>ClassCtrl : "POST /class (含 beastId)"
ClassCtrl->>ClassSvc : "创建班级"
ClassSvc->>DB : "写入 t_class(beastId)"
ClassSvc->>PetSvc : "校验/初始化神兽(可选)"
PetSvc-->>ClassSvc : "校验结果"
ClassSvc-->>Admin : "返回成功"
```

图表来源
- [ClassController.java:48-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L48-L57)
- [init.sql:68-81](file://sql/init.sql#L68-L81)
- [init.sql:99-119](file://sql/init.sql#L99-L119)

章节来源
- [ClassController.java:48-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L48-L57)
- [init.sql:68-81](file://sql/init.sql#L68-L81)
- [init.sql:99-119](file://sql/init.sql#L99-L119)

### 班级统计分析与报表生成
- 当前模块未提供统计接口。可基于现有表结构扩展：
  - 班级维度：学生人数、平均积分、任务完成率等。
  - 年级/学校维度：班级数量、学生总数、神兽等级分布等。
- 建议：
  - 新增聚合查询接口，使用 MyBatis-Plus 的 QueryWrapper 或自定义 SQL。
  - 对高频统计指标引入缓存（如 Redis），定期刷新。
  - 导出报表功能可结合异步任务与模板引擎。

[本节为概念性说明，不直接分析具体文件]

### API 接口使用示例与批量操作指南
- 班级接口
  - GET /class/list?page=&size=&schoolId=&gradeId=
  - GET /class/{id}
  - POST /class (body: schoolId, gradeId, className, teacherId?)
- 学校接口
  - GET /school/list?page=&size=&schoolName=
  - GET /school/{id}
  - POST /school (body: schoolName, address?, logo?)
  - PUT /school/{id} (body: schoolName?, address?, logo?)
  - DELETE /school/{id}

批量操作建议：
- 批量创建班级：在服务端提供批量接口，内部使用事务包裹多条 save 操作。
- 批量导入学生：读取 Excel/CSV，分批插入，失败重试与错误报告。
- 批量更新班主任：根据班级ID集合更新 teacherId，注意并发与幂等。

章节来源
- [ClassController.java:25-57](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L25-L57)
- [SchoolController.java:24-78](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L24-L78)

### 数据迁移方案
- 初始脚本：sql/init.sql 提供建库、建表与初始数据。
- 迁移步骤：
  - 执行 init.sql 完成基础结构初始化。
  - 针对增量变更编写迁移脚本（命名规范：Vx__描述.sql），按顺序执行。
  - 对大表变更（加索引、改列）采用在线DDL工具或分时段执行，避免锁表。
  - 回滚策略：保留反向脚本，必要时重建快照。

章节来源
- [init.sql:1-319](file://sql/init.sql#L1-L319)

### 性能优化策略
- 索引优化：
  - 已有索引：t_class(school_id, grade_id)、t_student(class_id, user_id)、t_beast(class_id, stage, level) 等。
  - 按需补充复合索引，覆盖常用查询条件组合。
- 分页与查询：
  - 使用分页插件，避免全表扫描。
  - 复杂查询尽量下推到数据库，减少应用层计算。
- 缓存：
  - 热点字典（学校、年级）缓存至 Redis，设置合理过期时间。
- 连接池与慢SQL：
  - 调整 Druid 参数，开启慢SQL监控。
  - 定期分析慢查询日志，优化语句。

章节来源
- [init.sql:68-96](file://sql/init.sql#L68-L96)
- [init.sql:99-119](file://sql/init.sql#L99-L119)

### 权限控制与数据访问限制
- 当前模块未内置鉴权逻辑。建议：
  - 在网关层统一鉴权（Sa-Token），拦截受保护接口。
  - 在 Service 层实施数据权限：按登录用户的学校/角色过滤数据。
  - 对敏感操作（删除、批量更新）增加二次确认与审计日志。

[本节为概念性说明，不直接分析具体文件]

## 依赖关系分析
beast-class 模块内部依赖清晰，外部依赖主要为数据库与公共模块（BaseEntity、异常、响应体等）。

```mermaid
graph LR
CC["ClassController"] --> CS["ClassService"]
CS --> CSI["ClassServiceImpl"]
CSI --> CM["ClassMapper"]
CM --> DB["MySQL"]
SC["SchoolController"] --> SS["SchoolService"]
SS --> SSI["SchoolServiceImpl"]
SSI --> SM["SchoolMapper"]
SM --> DB
```

图表来源
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [ClassService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/ClassService.java#L1-L8)
- [ClassServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/ClassServiceImpl.java#L1-L12)
- [ClassMapper.java:1-10](file://beast-class/src/main/java/com/campusbeast/classs/mapper/ClassMapper.java#L1-L10)
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)
- [SchoolService.java:1-8](file://beast-class/src/main/java/com/campusbeast/classs/service/SchoolService.java#L1-L8)
- [SchoolServiceImpl.java:1-12](file://beast-class/src/main/java/com/campusbeast/classs/service/impl/SchoolServiceImpl.java#L1-L12)
- [SchoolMapper.java:1-10](file://beast-class/src/main/java/com/campusbeast/classs/mapper/SchoolMapper.java#L1-L10)

章节来源
- [ClassController.java:1-73](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L1-L73)
- [SchoolController.java:1-97](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L1-L97)

## 性能考虑
- 查询路径短、无复杂JOIN，适合高并发场景。
- 建议对频繁筛选字段（schoolId、gradeId、class_id）建立合适索引。
- 对统计与报表类接口引入缓存与异步化，降低实时压力。

[本节为通用指导，不直接分析具体文件]

## 故障排查指南
- 常见错误
  - 404 班级/学校不存在：检查路径参数与数据是否存在。
  - 参数校验失败：检查必填字段是否缺失或格式不正确。
  - 分页为空：检查查询条件与索引命中情况。
- 定位方法
  - 查看 Controller 抛出的业务异常与返回码。
  - 检查数据库索引与慢查询日志。
  - 核对逻辑删除字段（deleted）是否被误过滤。

章节来源
- [ClassController.java:39-46](file://beast-class/src/main/java/com/campusbeast/classs/controller/ClassController.java#L39-L46)
- [SchoolController.java:35-42](file://beast-class/src/main/java/com/campusbeast/classs/controller/SchoolController.java#L35-L42)

## 结论
beast-class 提供了基础的学校-年级-班级与学生管理能力，具备清晰的层次结构与良好的扩展性。后续可重点完善班主任与神兽的一致性校验、统计分析接口、权限控制与批量操作能力，并结合缓存与索引优化提升整体性能。

## 附录
- 相关实体与表结构参考：
  - 班级实体与表：Classs.java、t_class
  - 学校实体与表：School.java、t_school
  - 年级实体与表：Grade.java、t_grade
  - 学生实体与表：Student.java、t_student

章节来源
- [Classs.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Classs.java#L1-L23)
- [School.java:1-21](file://beast-class/src/main/java/com/campusbeast/classs/entity/School.java#L1-L21)
- [Grade.java:1-17](file://beast-class/src/main/java/com/campusbeast/classs/entity/Grade.java#L1-L17)
- [Student.java:1-23](file://beast-class/src/main/java/com/campusbeast/classs/entity/Student.java#L1-L23)
- [init.sql:44-96](file://sql/init.sql#L44-L96)