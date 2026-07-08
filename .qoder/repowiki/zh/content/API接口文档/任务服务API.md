# 任务服务API

<cite>
**本文引用的文件列表**
- [beast-task/TaskController.java](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java)
- [beast-task/TaskService.java](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java)
- [beast-task/TaskServiceImpl.java](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java)
- [beast-task/Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [beast-task/StudentTask.java](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java)
- [beast-task/ScoreLog.java](file://beast-task/src/main/java/com/campusbeast/task/entity/ScoreLog.java)
- [common/PetFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java)
- [common/StudentFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/StudentFeignClient.java)
- [sql/init.sql](file://sql/init.sql)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细接口说明](#详细接口说明)
6. [数据模型与状态流转](#数据模型与状态流转)
7. [依赖关系分析](#依赖关系分析)
8. [性能与可靠性](#性能与可靠性)
9. [故障排查指南](#故障排查指南)
10. [结论](#结论)

## 简介
本文件为“任务服务模块”的完整API文档，覆盖学习任务的发布、分配、完成与奖励发放全流程。文档包含：
- 任务实体与学生任务实体的数据结构定义（字段、类型、约束）
- 任务状态与进度跟踪机制
- 任务创建、更新、查询、完成的调用示例与参数说明
- 任务与用户、班级的关联关系
- 任务奖励系统与积分计算逻辑
- 任务完成验证与自动奖励发放的业务流程

## 项目结构
任务服务位于 beast-task 微服务中，对外暴露 REST API，内部通过 Feign 客户端与 beast-pet（神兽系统）、beast-class（班级/学生系统）交互，实现经验与积分的联动发放。

```mermaid
graph TB
subgraph "网关"
GW["网关"]
end
subgraph "任务服务(beast-task)"
TC["TaskController<br/>REST控制器"]
TS["TaskService<br/>业务接口"]
TSI["TaskServiceImpl<br/>业务实现"]
ENT_T["Task<br/>任务实体"]
ENT_ST["StudentTask<br/>学生任务实体"]
ENT_SL["ScoreLog<br/>积分流水实体"]
MAP_T["TaskMapper"]
MAP_ST["StudentTaskMapper"]
MAP_SL["ScoreLogMapper"]
end
subgraph "外部服务"
PF["PetFeignClient<br/>beast-pet(神兽)"]
SF["StudentFeignClient<br/>beast-class(学生/班级)"]
end
subgraph "数据库"
DB[("MySQL<br/>t_task / t_student_task / t_score_log")]
end
GW --> TC
TC --> TS
TS --> TSI
TSI --> MAP_T
TSI --> MAP_ST
TSI --> MAP_SL
TSI --> PF
TSI --> SF
MAP_T --> DB
MAP_ST --> DB
MAP_SL --> DB
```

图表来源
- [beast-task/TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [beast-task/TaskService.java:1-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L1-L17)
- [beast-task/TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)
- [common/PetFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L24)
- [common/StudentFeignClient.java:1-19](file://beast-common/src/main/java/com/campusbeast/common/feign/StudentFeignClient.java#L1-L19)
- [sql/init.sql:157-210](file://sql/init.sql#L157-L210)

章节来源
- [beast-task/TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [beast-task/TaskService.java:1-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L1-L17)
- [beast-task/TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)
- [common/PetFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L24)
- [common/StudentFeignClient.java:1-19](file://beast-common/src/main/java/com/campusbeast/common/feign/StudentFeignClient.java#L1-L19)
- [sql/init.sql:157-210](file://sql/init.sql#L157-L210)

## 核心组件
- TaskController：提供任务列表、详情、创建、接受、完成等HTTP接口
- TaskService/TaskServiceImpl：封装任务可用列表、接受任务、完成任务及奖励发放等业务逻辑
- 实体模型：Task、StudentTask、ScoreLog 对应数据库表 t_task、t_student_task、t_score_log
- Feign客户端：PetFeignClient（调用神兽服务加经验）、StudentFeignClient（调用班级服务给学生加分）

章节来源
- [beast-task/TaskController.java:17-75](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L17-L75)
- [beast-task/TaskService.java:9-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L9-L17)
- [beast-task/TaskServiceImpl.java:24-41](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L24-L41)
- [beast-task/Task.java:1-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L1-L39)
- [beast-task/StudentTask.java:1-23](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java#L1-L23)
- [beast-task/ScoreLog.java:1-22](file://beast-task/src/main/java/com/campusbeast/task/entity/ScoreLog.java#L1-L22)
- [common/PetFeignClient.java:12-23](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L12-L23)
- [common/StudentFeignClient.java:10-18](file://beast-common/src/main/java/com/campusbeast/common/feign/StudentFeignClient.java#L10-L18)

## 架构总览
任务服务在完成任务时，会同时触发两条奖励链路：
- 给班级神兽增加经验（通过 PetFeignClient 调用 beast-pet）
- 给学生增加积分并记录积分流水（通过 StudentFeignClient 调用 beast-class，并在本地写入 t_score_log）

```mermaid
sequenceDiagram
participant C as "客户端"
participant TC as "TaskController"
participant TS as "TaskServiceImpl"
participant PET as "PetFeignClient(beast-pet)"
participant STU as "StudentFeignClient(beast-class)"
participant DB as "数据库(t_student_task/t_score_log)"
C->>TC : POST /task/complete/{studentTaskId}?classId=...
TC->>TS : completeTask(studentTaskId, classId)
TS->>DB : 读取并校验学生任务状态
TS->>DB : 更新任务状态为已完成，累计次数+1，记录完成时间
alt 任务配置了经验奖励且classId有效
TS->>PET : addExp(classId, {exp, source})
PET-->>TS : 返回结果(可能异常)
end
alt 经验奖励>0则按一半折算为学生积分
TS->>STU : addScore(studentId, scoreReward)
STU-->>TS : 返回结果(可能异常)
TS->>DB : 插入积分流水记录
end
TS-->>TC : 成功
TC-->>C : 200 OK
```

图表来源
- [beast-task/TaskController.java:71-75](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L71-L75)
- [beast-task/TaskServiceImpl.java:86-139](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L86-L139)
- [common/PetFeignClient.java:21-23](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L21-L23)
- [common/StudentFeignClient.java:16-17](file://beast-common/src/main/java/com/campusbeast/common/feign/StudentFeignClient.java#L16-L17)
- [sql/init.sql:197-210](file://sql/init.sql#L197-L210)

## 详细接口说明

### 通用约定
- 基础路径：/task
- 统一响应体：R<T>（包含状态码、消息、数据）
- 鉴权：由网关或认证服务负责，具体令牌校验不在本模块内处理

### 获取可接取的任务列表
- 方法：GET
- 路径：/task/list
- 请求参数：
  - studentId（可选）：用于过滤当前学生的任务视图（当前实现未使用，仅返回启用中的任务）
- 响应：
  - data：任务列表（Task 对象数组）
- 错误：
  - 无特殊业务错误；若出现全局异常，将返回统一错误格式

章节来源
- [beast-task/TaskController.java:27-31](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L27-L31)
- [beast-task/TaskServiceImpl.java:43-49](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L43-L49)

### 根据ID获取任务详情
- 方法：GET
- 路径：/task/{id}
- 路径参数：
  - id：任务ID
- 响应：
  - data：任务对象（Task）
- 错误：
  - 404：任务不存在

章节来源
- [beast-task/TaskController.java:33-40](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L33-L40)

### 创建任务
- 方法：POST
- 路径：/task
- 请求体：CreateRequest
  - taskName（必填）：任务名称
  - taskType（选填）：任务类型（DAILY/WEEKLY/ONCE）
  - difficulty（选填）：难度等级（1简单/2中等/3困难）
  - expReward（选填）：经验奖励
  - energyReward（选填）：精力奖励
  - healthReward（选填）：健康奖励
  - happinessReward（选填）：快乐奖励
  - affinityReward（选填）：亲密度奖励
  - description（选填）：描述
  - icon（选填）：图标
  - repeatType（选填）：重复类型（0不重复/1每日/2每周）
  - maxCount（选填）：最大完成次数
- 响应：
  - data：创建后的任务对象（Task），默认 status=1（启用）
- 错误：
  - 参数校验失败：返回统一错误

章节来源
- [beast-task/TaskController.java:42-60](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L42-L60)
- [beast-task/TaskController.java:77-103](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L77-L103)
- [beast-task/Task.java:11-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L11-L39)
- [sql/init.sql:157-179](file://sql/init.sql#L157-L179)

### 接受任务
- 方法：POST
- 路径：/task/accept
- 请求体：AcceptRequest
  - studentId（必填）：学生ID
  - taskId（必填）：任务ID
- 响应：
  - data：学生任务对象（StudentTask）
- 业务规则：
  - 任务必须存在且处于启用状态
  - 若已存在进行中记录，直接返回
  - 若任务不可重复且已完成，拒绝接受
  - 若可重复但已达到最大完成次数，拒绝接受
- 错误：
  - 400：无法接受任务

章节来源
- [beast-task/TaskController.java:62-69](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L62-L69)
- [beast-task/TaskServiceImpl.java:51-84](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L51-L84)
- [beast-task/StudentTask.java:11-23](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java#L11-L23)

### 完成任务
- 方法：POST
- 路径：/task/complete/{studentTaskId}
- 路径参数：
  - studentTaskId：学生任务ID
- 查询参数：
  - classId：班级ID（用于给班级神兽加经验）
- 响应：
  - data：空
- 业务流程：
  - 校验学生任务是否存在且状态为进行中
  - 更新学生任务状态为已完成，completedCount+1，记录 completedTime
  - 若任务配置了经验奖励且 classId 有效，调用 beast-pet 给班级神兽加经验
  - 若经验奖励>0，按经验的一半折算为学生积分，调用 beast-class 给学生加分，并写入积分流水
- 错误：
  - 若任务不存在或状态非进行中，静默返回成功（幂等保护）

章节来源
- [beast-task/TaskController.java:71-75](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L71-L75)
- [beast-task/TaskServiceImpl.java:86-139](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L86-L139)
- [common/PetFeignClient.java:21-23](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L21-L23)
- [common/StudentFeignClient.java:16-17](file://beast-common/src/main/java/com/campusbeast/common/feign/StudentFeignClient.java#L16-L17)
- [sql/init.sql:197-210](file://sql/init.sql#L197-L210)

### 调用示例（以JSON为例）
- 创建任务
  - 请求：POST /task
  - 请求体：
    - taskName: "每天签到"
    - taskType: "DAILY"
    - difficulty: 1
    - expReward: 10
    - repeatType: 1
    - maxCount: 1
    - description: "每天登录签到获得奖励"
  - 响应：data 包含新创建的 Task 对象
- 接受任务
  - 请求：POST /task/accept
  - 请求体：
    - studentId: 1001
    - taskId: 1
  - 响应：data 包含 StudentTask 对象
- 完成任务
  - 请求：POST /task/complete/1?classId=10
  - 响应：data 为空

章节来源
- [beast-task/TaskController.java:42-75](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L42-L75)

## 数据模型与状态流转

### 任务实体（Task）
- 表名：t_task
- 关键字段：
  - id：主键
  - task_name：任务名称
  - task_type：任务类型（DAILY/WEEKLY/ONCE）
  - difficulty：难度（1简单/2中等/3困难）
  - exp_reward：经验奖励
  - energy_reward：精力奖励
  - health_reward：健康奖励
  - happiness_reward：快乐奖励
  - affinity_reward：亲密度奖励
  - description：描述
  - icon：图标
  - status：状态（0禁用/1启用）
  - repeat_type：重复类型（0不重复/1每日/2每周）
  - max_count：最大完成次数
  - create_time/update_time/deleted/version：审计与乐观锁字段

章节来源
- [beast-task/Task.java:11-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L11-L39)
- [sql/init.sql:157-179](file://sql/init.sql#L157-L179)

### 学生任务实体（StudentTask）
- 表名：t_student_task
- 关键字段：
  - id：主键
  - student_id：学生ID
  - task_id：任务ID
  - status：状态（0进行中/1已取消/2已完成）
  - completed_count：已完成次数
  - completed_time：完成时间（字符串格式）
  - create_time/update_time/deleted/version：审计与乐观锁字段

章节来源
- [beast-task/StudentTask.java:11-23](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java#L11-L23)
- [sql/init.sql:181-195](file://sql/init.sql#L181-L195)

### 积分流水实体（ScoreLog）
- 表名：t_score_log
- 关键字段：
  - id：主键
  - student_id：学生ID
  - score：积分变化值
  - source：来源（如 TASK:任务名称）
  - remark：备注
  - create_time/update_time/deleted/version：审计与乐观锁字段

章节来源
- [beast-task/ScoreLog.java:11-21](file://beast-task/src/main/java/com/campusbeast/task/entity/ScoreLog.java#L11-L21)
- [sql/init.sql:197-210](file://sql/init.sql#L197-L210)

### 任务状态与进度流转
```mermaid
stateDiagram-v2
[*] --> 进行中 : "接受任务"
进行中 --> 已完成 : "完成任务"
进行中 --> 已取消 : "取消任务"
已完成 --> [*]
已取消 --> [*]
```

图表来源
- [beast-task/StudentTask.java:17-21](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java#L17-L21)
- [beast-task/TaskServiceImpl.java:99-103](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L99-L103)

### 任务与用户、班级的关联关系
- 学生与班级：学生表 t_student 包含 class_id，表示所属班级
- 班级与神兽：班级表 t_class 包含 beast_id，表示该班级的神兽
- 任务完成奖励：
  - 通过 classId 调用 beast-pet 给班级神兽加经验
  - 通过 studentId 调用 beast-class 给学生加分

章节来源
- [sql/init.sql:68-96](file://sql/init.sql#L68-L96)
- [sql/init.sql:98-119](file://sql/init.sql#L98-L119)
- [beast-task/TaskServiceImpl.java:105-136](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L105-L136)

## 依赖关系分析
- 任务服务依赖的外部服务：
  - beast-pet：通过 PetFeignClient 提供 addExp 接口，用于给班级神兽增加经验
  - beast-class：通过 StudentFeignClient 提供 addScore 接口，用于给学生增加积分
- 本地持久化：
  - TaskMapper、StudentTaskMapper、ScoreLogMapper 分别操作 t_task、t_student_task、t_score_log

```mermaid
classDiagram
class TaskController {
+list(studentId)
+getById(id)
+create(request)
+accept(request)
+complete(studentTaskId, classId)
}
class TaskService {
+getAvailableTasks(studentId) List<Task>
+acceptTask(studentId, taskId) StudentTask
+completeTask(studentTaskId, classId) void
}
class TaskServiceImpl {
-studentTaskMapper
-scoreLogMapper
-petFeignClient
-studentFeignClient
+getAvailableTasks(...)
+acceptTask(...)
+completeTask(...)
}
class Task
class StudentTask
class ScoreLog
class PetFeignClient {
+addExp(classId, request)
}
class StudentFeignClient {
+addScore(id, score)
}
TaskController --> TaskService : "调用"
TaskService <|.. TaskServiceImpl : "实现"
TaskServiceImpl --> PetFeignClient : "远程调用"
TaskServiceImpl --> StudentFeignClient : "远程调用"
TaskServiceImpl --> Task : "读写"
TaskServiceImpl --> StudentTask : "读写"
TaskServiceImpl --> ScoreLog : "写入"
```

图表来源
- [beast-task/TaskController.java:17-75](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L17-L75)
- [beast-task/TaskService.java:9-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L9-L17)
- [beast-task/TaskServiceImpl.java:24-41](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L24-L41)
- [common/PetFeignClient.java:12-23](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L12-L23)
- [common/StudentFeignClient.java:10-18](file://beast-common/src/main/java/com/campusbeast/common/feign/StudentFeignClient.java#L10-L18)

## 性能与可靠性
- 事务边界：接受任务与完成任务均使用 @Transactional，保证本地数据一致性
- 幂等性：
  - 接受任务：若已存在进行中学生任务，直接返回，避免重复创建
  - 完成任务：对非进行中任务静默返回，避免重复发放奖励
- 容错策略：
  - 远程调用异常被捕获并记录日志，不影响本地任务状态更新与积分流水写入
- 索引优化：
  - t_task 与 t_student_task 的关键查询字段（status、deleted、student_id、task_id）均有索引支持

章节来源
- [beast-task/TaskServiceImpl.java:51-84](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L51-L84)
- [beast-task/TaskServiceImpl.java:86-139](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L86-L139)
- [sql/init.sql:177-195](file://sql/init.sql#L177-L195)

## 故障排查指南
- 常见问题
  - 无法接受任务：检查任务是否启用、是否已达最大完成次数、是否已有进行中记录
  - 完成任务无奖励：确认 classId 是否正确传入；检查 beast-pet 与 beast-class 服务可用性
  - 积分未到账：查看积分流水表 t_score_log 是否有记录；检查 StudentFeignClient 调用是否成功
- 定位手段
  - 查看服务日志中的警告信息（如“积分发放失败”、“神兽经验发放失败”）
  - 核对数据库记录：t_student_task 的状态与 completed_count、completed_time
  - 核对 t_score_log 的 source 与 remark 字段，确认来源为 TASK:任务名称

章节来源
- [beast-task/TaskServiceImpl.java:113-136](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L113-L136)
- [sql/init.sql:197-210](file://sql/init.sql#L197-L210)

## 结论
任务服务提供了从任务发布到完成的全链路能力，并通过跨服务协作实现了经验与积分的联动奖励。其设计具备较好的幂等性与容错性，适合在高并发场景下稳定运行。后续可扩展更丰富的任务类型、条件判定与成就联动，进一步提升激励效果。