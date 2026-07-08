# 任务服务 (beast-task)

<cite>
**本文引用的文件**   
- [Task.java](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java)
- [StudentTask.java](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java)
- [TaskController.java](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java)
- [TaskService.java](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java)
- [TaskServiceImpl.java](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java)
- [TaskMapper.java](file://beast-task/src/main/java/com/campusbeast/task/mapper/TaskMapper.java)
- [StudentTaskMapper.java](file://beast-task/src/main/java/com/campusbeast/task/mapper/StudentTaskMapper.java)
- [PetFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java)
- [UserFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java)
- [TaskFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java)
- [init.sql](file://sql/init.sql)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与扩展性](#性能与扩展性)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：API 使用示例与批量操作](#附录api-使用示例与批量操作)

## 简介
本文件面向 CampusBeast 的任务服务（beast-task），聚焦以下目标：
- 深入解释任务实体 Task 与学生任务实体 StudentTask 的数据模型设计
- 详细说明任务的创建、发布、接受、完成与奖励发放的完整生命周期管理
- 阐述任务进度跟踪与状态管理机制
- 介绍任务类型分类与难度等级系统
- 提供任务管理的 API 接口使用示例与批量操作指南
- 说明当前实现中的调度策略与异步处理机制，并给出可落地的优化建议
- 涵盖任务数据统计与完成率分析能力现状与扩展方向

## 项目结构
beast-task 模块采用典型的分层架构：
- 控制器层：暴露 REST 接口，负责参数校验与响应封装
- 服务层：编排业务逻辑，维护事务边界，协调外部服务
- 数据访问层：基于 MyBatis-Plus 的 Mapper 接口
- 实体层：对应数据库表结构的领域对象
- 跨服务调用：通过 Feign Client 与 beast-pet、beast-class 等子服务交互

```mermaid
graph TB
subgraph "beast-task"
C["TaskController<br/>REST 接口"] --> S["TaskService / TaskServiceImpl<br/>业务编排"]
S --> M1["TaskMapper"]
S --> M2["StudentTaskMapper"]
S --> F1["PetFeignClient<br/>beast-pet"]
S --> F2["UserFeignClient<br/>beast-user(积分)"]
end
subgraph "数据库"
DB1["t_task"]
DB2["t_student_task"]
DB3["t_score_log"]
end
M1 --> DB1
M2 --> DB2
S --> DB3
```

图表来源
- [TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [TaskService.java:1-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L1-L17)
- [TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)
- [TaskMapper.java:1-10](file://beast-task/src/main/java/com/campusbeast/task/mapper/TaskMapper.java#L1-L10)
- [StudentTaskMapper.java:1-10](file://beast-task/src/main/java/com/campusbeast/task/mapper/StudentTaskMapper.java#L1-L10)
- [PetFeignClient.java:1-27](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L27)
- [UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

章节来源
- [TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [TaskService.java:1-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L1-L17)
- [TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)
- [TaskMapper.java:1-10](file://beast-task/src/main/java/com/campusbeast/task/mapper/TaskMapper.java#L1-L10)
- [StudentTaskMapper.java:1-10](file://beast-task/src/main/java/com/campusbeast/task/mapper/StudentTaskMapper.java#L1-L10)
- [PetFeignClient.java:1-27](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L27)
- [UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

## 核心组件
- 任务实体 Task：定义任务元数据、奖励配置、重复策略与状态
- 学生任务实体 StudentTask：记录学生与任务的关联、执行状态与完成计数
- 控制器 TaskController：提供任务列表、详情、创建、接受、完成等接口
- 服务 TaskService/Impl：实现任务可用性过滤、接受规则、完成流程与奖励发放
- Mapper：MyBatis-Plus 基础映射接口
- Feign 客户端：跨服务调用神兽经验与学生积分

章节来源
- [Task.java:1-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L1-L39)
- [StudentTask.java:1-23](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java#L1-L23)
- [TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [TaskService.java:1-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L1-L17)
- [TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)

## 架构总览
任务服务在微服务架构中承担“任务中心”的职责，对外暴露统一接口，对内协调数据库与外部服务。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Controller as "TaskController"
participant Service as "TaskServiceImpl"
participant DB as "MySQL(t_task/t_student_task)"
participant Pet as "beast-pet(PetFeignClient)"
participant User as "beast-user(UserFeignClient)"
Client->>Controller : POST /task/accept
Controller->>Service : acceptTask(studentId, taskId)
Service->>DB : 查询任务与已存在的学生任务
Service-->>Controller : 返回学生任务或拒绝
Controller-->>Client : 返回接受结果
Client->>Controller : POST /task/complete/{studentTaskId}?classId=...
Controller->>Service : completeTask(studentTaskId, classId)
Service->>DB : 更新学生任务状态与完成次数
Service->>Pet : addExp(classId, {exp, source})
Service->>User : addScore(studentId, scoreReward)
Service->>DB : 插入积分流水 t_score_log
Service-->>Controller : 完成
Controller-->>Client : 返回成功
```

图表来源
- [TaskController.java:62-75](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L62-L75)
- [TaskServiceImpl.java:52-139](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L52-L139)
- [PetFeignClient.java:21-22](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L21-L22)
- [UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

## 详细组件分析

### 数据模型设计
- 任务表 t_task
  - 关键字段：任务名称、任务类型、难度、各类奖励、描述、图标、状态、重复类型、最大完成次数
  - 索引：按任务类型与状态建立索引，便于筛选可用任务
- 学生任务表 t_student_task
  - 关键字段：学生ID、任务ID、状态、已完成次数、完成时间
  - 索引：按学生ID、任务ID、状态建立索引，支持高效查询与统计
- 积分流水表 t_score_log
  - 关键字段：学生ID、积分变化、来源、备注
  - 索引：按学生ID与来源建立索引，便于对账与分析

```mermaid
erDiagram
T_TASK {
bigint id PK
string task_name
string task_type
int difficulty
int exp_reward
int energy_reward
int health_reward
int happiness_reward
int affinity_reward
string description
string icon
int status
int repeat_type
int max_count
}
T_STUDENT_TASK {
bigint id PK
bigint student_id
bigint task_id FK
int status
int completed_count
string completed_time
}
T_SCORE_LOG {
bigint id PK
bigint student_id
int score
string source
string remark
}
T_STUDENT_TASK ||--o{ T_TASK : "关联"
T_STUDENT_TASK ||--o{ T_SCORE_LOG : "产生积分流水"
```

图表来源
- [init.sql:158-195](file://sql/init.sql#L158-L195)

章节来源
- [Task.java:1-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L1-L39)
- [StudentTask.java:1-23](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java#L1-L23)
- [init.sql:158-210](file://sql/init.sql#L158-L210)

### 任务生命周期管理
- 创建与发布
  - 通过创建接口写入任务，默认启用状态；发布即表示任务进入可用池
- 接受
  - 校验任务是否启用；根据重复策略与最大次数限制决定是否允许再次接受
- 完成
  - 将学生任务置为已完成，累加完成次数并记录完成时间
  - 发放班级神兽经验（通过 Feign 调用）
  - 计算并发放学生积分（通过 Feign 调用），同时写入积分流水
- 奖励发放
  - 经验值直接下发至班级神兽
  - 积分按经验值的一半发放，确保激励平衡

```mermaid
flowchart TD
Start(["开始"]) --> CheckTask["检查任务是否存在且启用"]
CheckTask --> |否| Reject["拒绝接受"]
CheckTask --> |是| CheckExist["查询该学生是否已有该任务记录"]
CheckExist --> HasRecord{"存在记录?"}
HasRecord --> |否| CreateRecord["创建学生任务记录(进行中)"]
HasRecord --> |是| CheckStatus["检查状态与重复策略"]
CheckStatus --> Allow{"允许再次接受?"}
Allow --> |否| Reject
Allow --> |是| CreateRecord
CreateRecord --> End(["结束"])
```

图表来源
- [TaskServiceImpl.java:52-84](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L52-L84)

章节来源
- [TaskController.java:42-69](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L42-L69)
- [TaskServiceImpl.java:52-84](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L52-L84)

### 任务进度跟踪与状态管理
- 任务状态
  - 任务表 status：0 禁用、1 启用
  - 学生任务表 status：0 进行中、1 已取消、2 已完成
- 进度字段
  - completed_count：累计完成次数
  - completed_time：最近一次完成时间
- 可用性过滤
  - 仅返回启用且未删除的任务供学生选择

章节来源
- [TaskServiceImpl.java:44-49](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L44-L49)
- [init.sql:158-195](file://sql/init.sql#L158-L195)

### 任务类型与难度等级
- 任务类型
  - DAILY：每日任务
  - WEEKLY：每周任务
  - ONCE：一次性任务
- 难度等级
  - 1 简单、2 中等、3 困难
- 重复策略
  - repeat_type：0 不重复、1 每日、2 每周
  - max_count：最大完成次数（结合 repeat_type 控制）

章节来源
- [Task.java:13-37](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L13-L37)
- [init.sql:158-179](file://sql/init.sql#L158-L179)

### 奖励发放与跨服务集成
- 神兽经验
  - 通过 PetFeignClient.addExp 向 beast-pet 服务发放经验
- 学生积分
  - 通过 UserFeignClient.addScore 向 beast-user 服务发放积分
  - 同步写入 t_score_log 积分流水，便于审计与分析

```mermaid
sequenceDiagram
participant Svc as "TaskServiceImpl"
participant Pet as "beast-pet"
participant User as "beast-user"
participant DB as "t_score_log"
Svc->>Pet : addExp(classId, {exp, source})
Svc->>User : addScore(studentId, scoreReward)
Svc->>DB : insert(scoreLog)
```

图表来源
- [TaskServiceImpl.java:105-136](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L105-L136)
- [PetFeignClient.java:21-22](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L21-L22)
- [UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

章节来源
- [TaskServiceImpl.java:105-136](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L105-L136)

### 类图（代码级）
```mermaid
classDiagram
class Task {
+String taskName
+String taskType
+Integer difficulty
+Integer expReward
+Integer energyReward
+Integer healthReward
+Integer happinessReward
+Integer affinityReward
+String description
+String icon
+Integer status
+Integer repeatType
+Integer maxCount
}
class StudentTask {
+Long studentId
+Long taskId
+Integer status
+Integer completedCount
+String completedTime
}
class TaskController {
+list(studentId)
+getById(id)
+create(request)
+acceptTask(request)
+completeTask(studentTaskId, classId)
}
class TaskService {
+getAvailableTasks(studentId) Task[]
+acceptTask(studentId, taskId) StudentTask
+completeTask(studentTaskId, classId) void
}
class TaskServiceImpl {
-StudentTaskMapper studentTaskMapper
-ScoreLogMapper scoreLogMapper
-PetFeignClient petFeignClient
-StudentFeignClient studentFeignClient
}
class PetFeignClient {
+addExp(classId, request) R~Object~
}
class UserFeignClient {
+addScore(userId, score) R~Object~
}
TaskController --> TaskService : "调用"
TaskServiceImpl ..|> TaskService : "实现"
TaskServiceImpl --> PetFeignClient : "发放经验"
TaskServiceImpl --> UserFeignClient : "发放积分"
```

图表来源
- [Task.java:1-39](file://beast-task/src/main/java/com/campusbeast/task/entity/Task.java#L1-L39)
- [StudentTask.java:1-23](file://beast-task/src/main/java/com/campusbeast/task/entity/StudentTask.java#L1-L23)
- [TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [TaskService.java:1-17](file://beast-task/src/main/java/com/campusbeast/task/service/TaskService.java#L1-L17)
- [TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)
- [PetFeignClient.java:1-27](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L27)
- [UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)

## 依赖关系分析
- 内部依赖
  - TaskController 依赖 TaskService
  - TaskServiceImpl 依赖 StudentTaskMapper、ScoreLogMapper、PetFeignClient、StudentFeignClient
- 外部依赖
  - PetFeignClient 对接 beast-pet 服务
  - UserFeignClient 对接 beast-user 服务
- 反向调用
  - TaskFeignClient 由其他服务调用 beast-task 的公开接口（如 /task/list、/task/{id}）

```mermaid
graph LR
TC["TaskController"] --> TS["TaskServiceImpl"]
TS --> STM["StudentTaskMapper"]
TS --> TSM["TaskMapper"]
TS --> PFC["PetFeignClient(beast-pet)"]
TS --> UFC["UserFeignClient(beast-user)"]
OTH["其他服务"] --> TFC["TaskFeignClient(beast-task)"]
```

图表来源
- [TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)
- [PetFeignClient.java:1-27](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java#L1-L27)
- [UserFeignClient.java:1-24](file://beast-common/src/main/java/com/campusbeast/common/feign/UserFeignClient.java#L1-L24)
- [TaskFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L1-L17)

章节来源
- [TaskController.java:1-114](file://beast-task/src/main/java/com/campusbeast/task/controller/TaskController.java#L1-L114)
- [TaskServiceImpl.java:1-141](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L1-L141)
- [TaskFeignClient.java:1-17](file://beast-common/src/main/java/com/campusbeast/common/feign/TaskFeignClient.java#L1-L17)

## 性能与扩展性
- 事务边界
  - 接受与完成均标注事务注解，保证本地数据一致性
- 外部调用容错
  - 经验与积分发放采用 try-catch 包裹，失败不影响主流程，但需关注补偿策略
- 可扩展点
  - 引入消息队列进行异步化：将经验与积分发放改为事件驱动，提升吞吐与解耦
  - 增加幂等键：避免重复提交导致重复奖励
  - 缓存热点任务：减少频繁读取 t_task 的压力
  - 分页与筛选：在 getAvailableTasks 中增加分页与条件筛选，降低网络与内存开销

[本节为通用指导，无需源码引用]

## 故障排查指南
- 常见问题定位
  - 无法接受任务：检查任务是否启用、是否已达最大完成次数或重复策略不允许
  - 任务完成无奖励：检查 classId 是否为空、经验值是否为正数、外部服务是否可用
  - 积分未到账：检查积分发放是否成功、积分流水是否写入
- 日志线索
  - 经验发放日志：包含 classId 与 exp 信息
  - 积分发放日志：包含 studentId 与 score 信息
  - 异常告警：记录外部调用失败的警告日志

章节来源
- [TaskServiceImpl.java:105-136](file://beast-task/src/main/java/com/campusbeast/task/service/impl/TaskServiceImpl.java#L105-L136)

## 结论
beast-task 以清晰的分层设计与明确的事务边界实现了任务的核心生命周期管理。当前实现已覆盖任务创建、接受、完成与奖励发放的关键路径，并通过 Feign 与外部服务集成。后续可在异步化、幂等性与可观测性方面进一步增强，以提升系统的稳定性与扩展性。

[本节为总结，无需源码引用]

## 附录：API 使用示例与批量操作

### 接口清单
- 获取可用任务列表
  - GET /task/list?studentId={studentId}
  - 说明：返回启用且未删除的任务集合
- 获取任务详情
  - GET /task/{id}
  - 说明：根据任务 ID 获取任务详情
- 创建任务
  - POST /task
  - 请求体字段：任务名称、任务类型、难度、各类奖励、描述、图标、重复类型、最大完成次数
  - 说明：创建后默认启用
- 接受任务
  - POST /task/accept
  - 请求体字段：学生ID、任务ID
  - 说明：根据重复策略与最大次数判断是否允许接受
- 完成任务
  - POST /task/complete/{studentTaskId}?classId={classId}
  - 说明：更新任务状态、发放经验与积分、记录积分流水

### 使用示例（概念性）
- 获取可用任务
  - 请求：GET /task/list?studentId=1001
  - 响应：任务列表
- 接受任务
  - 请求：POST /task/accept {"studentId":1001,"taskId":1}
  - 响应：学生任务对象
- 完成任务
  - 请求：POST /task/complete/10001?classId=1
  - 响应：成功提示

### 批量操作指南
- 批量接受
  - 建议在控制器层增加批量接受接口，循环调用现有 acceptTask，并在外层开启事务
- 批量完成
  - 建议在控制器层增加批量完成接口，循环调用现有 completeTask，并在外层开启事务
- 注意事项
  - 批量操作需考虑幂等与重试策略
  - 外部服务调用失败时，应记录失败明细并提供补偿任务

[本节为概念性指导，无需源码引用]