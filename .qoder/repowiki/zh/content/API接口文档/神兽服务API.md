# 神兽服务API

<cite>
**本文引用的文件**
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BeastService.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/BeastService.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [BeastEvolution.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java)
- [BeastGrowthLog.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java)
- [RankService.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/RankService.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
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
10. [附录：接口清单与数据模型](#附录接口清单与数据模型)

## 简介
本文件为“神兽服务模块”的API文档，覆盖神兽创建、属性管理、成长进化、经验值计算、成长日志记录与查询、等级与排名联动等核心能力。同时给出实体模型定义、业务规则与验证逻辑说明，并提供调用示例路径与流程图示，帮助前后端快速集成与排障。

## 项目结构
神兽服务位于 beast-pet 模块，采用 Controller-Service-Mapper 分层结构；实体与数据库表通过 MyBatis-Plus 注解映射；通用基础字段由 BaseEntity 提供；排名功能通过 RankService 暴露。

```mermaid
graph TB
subgraph "beast-pet"
C["BeastController"] --> S["BeastService / BeastServiceImpl"]
S --> M1["BeastMapper"]
S --> M2["BeastGrowthLogMapper"]
S --> RS["RankService"]
E1["Beast"] --- DB1["t_beast"]
E2["BeastGrowthLog"] --- DB2["t_beast_growth_log"]
E3["BeastEvolution"] --- DB3["t_beast_evolution"]
end
subgraph "beast-common"
BE["BaseEntity"]
end
E1 --> BE
E2 --> BE
E3 --> BE
```

图表来源
- [BeastController.java:1-123](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L1-L123)
- [BeastService.java:1-14](file://beast-pet/src/main/java/com/campusbeast/pet/service/BeastService.java#L1-L14)
- [BeastServiceImpl.java:1-115](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L1-L115)
- [Beast.java:1-35](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L1-L35)
- [BeastGrowthLog.java:1-27](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java#L1-L27)
- [BeastEvolution.java:1-31](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java#L1-L31)
- [RankService.java:1-15](file://beast-pet/src/main/java/com/campusbeast/pet/service/RankService.java#L1-L15)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)

章节来源
- [BeastController.java:1-123](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L1-L123)
- [BeastService.java:1-14](file://beast-pet/src/main/java/com/campusbeast/pet/service/BeastService.java#L1-L14)
- [BeastServiceImpl.java:1-115](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L1-L115)
- [RankService.java:1-15](file://beast-pet/src/main/java/com/campusbeast/pet/service/RankService.java#L1-L15)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)

## 核心组件
- 控制器层：对外暴露 REST API，负责参数校验、异常处理与统一响应封装。
- 服务层：实现神兽经验增长、升级判定、进化流程与日志落库；与 Mapper 交互持久化数据；与 RankService 协作更新班级排名。
- 实体层：Beast、BeastGrowthLog、BeastEvolution 对应数据库表；继承 BaseEntity 获得 id、时间戳、逻辑删除、乐观锁等通用字段。
- 数据访问层：MyBatis-Plus BaseMapper 提供标准 CRUD。
- 排名服务：提供班级内神兽排名更新与查询能力（接口定义在 RankService）。

章节来源
- [BeastController.java:1-123](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L1-L123)
- [BeastService.java:1-14](file://beast-pet/src/main/java/com/campusbeast/pet/service/BeastService.java#L1-L14)
- [BeastServiceImpl.java:1-115](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L1-L115)
- [Beast.java:1-35](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L1-L35)
- [BeastGrowthLog.java:1-27](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java#L1-L27)
- [BeastEvolution.java:1-31](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java#L1-L31)
- [RankService.java:1-15](file://beast-pet/src/main/java/com/campusbeast/pet/service/RankService.java#L1-L15)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)

## 架构总览
下图展示一次“增加经验并触发升级/进化”的端到端调用链。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "BeastController"
participant Svc as "BeastServiceImpl"
participant LogM as "BeastGrowthLogMapper"
participant Rank as "RankService"
Client->>Ctrl : POST "/beast/{id}/exp" {exp, source}
Ctrl->>Svc : addExp(id, exp, source)
Svc->>Svc : checkLevelUp()
alt 需要升级
Svc->>Svc : evolve(beastId)
Svc->>LogM : 插入LEVEL_UP/EVOLVE日志
else 未升级
Svc->>LogM : 插入EXP日志
end
Svc-->>Ctrl : 完成
Ctrl->>Rank : updateClassRank(classId, beastId, name, level, exp)
Ctrl-->>Client : 返回成功响应
```

图表来源
- [BeastController.java:64-90](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L64-L90)
- [BeastServiceImpl.java:33-113](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L33-L113)
- [RankService.java:6-12](file://beast-pet/src/main/java/com/campusbeast/pet/service/RankService.java#L6-L12)

## 详细组件分析

### 实体模型与数据权限
- 神兽实体 Beast
  - 关键字段：classId、name、species、stage、level、exp、energy、health、happiness、affinity、avatar
  - 继承 BaseEntity：id、createTime、updateTime、deleted、version
- 成长日志 BeastGrowthLog
  - 关键字段：beastId、changeType、changeValue、beforeValue、afterValue、source、remark
- 进化配置 BeastEvolution
  - 关键字段：species、fromStage、toStage、requireLevel、requireExp、conditionType、conditionValue、targetName、targetAvatar
- 数据权限控制
  - 当前接口以 classId 作为资源边界进行查询与操作，体现“按班级隔离”的数据范围。
  - 用户维度关联未在 beast-pet 中直接实现，建议在上层网关或认证服务结合用户上下文进行 classId 校验与授权。

章节来源
- [Beast.java:1-35](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L1-L35)
- [BeastGrowthLog.java:1-27](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java#L1-L27)
- [BeastEvolution.java:1-31](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java#L1-L31)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)
- [BeastController.java:38-45](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L38-L45)

### 经验值计算与升级算法
- 升级阈值函数：随等级指数增长，公式为 100 × 1.5^(level-1)。
- 升级判定：当 exp >= 下一等级所需经验时，扣除相应经验并提升等级，循环直至不满足条件。
- 升级后行为：记录 LEVEL_UP 日志，并尝试触发进化。

```mermaid
flowchart TD
Start(["进入 addExp"]) --> LoadBeast["加载神兽实体"]
LoadBeast --> CheckNull{"神兽存在?"}
CheckNull --> |否| EndNoop["结束(无操作)"]
CheckNull --> |是| AddExp["累计经验值"]
AddExp --> LoopCheck{"是否达到下一级阈值?"}
LoopCheck --> |是| LevelUp["等级+1<br/>剩余经验=exp-阈值"]
LevelUp --> LoopCheck
LoopCheck --> |否| UpdateBeast["保存神兽状态"]
UpdateBeast --> WriteExpLog["写入EXP日志"]
WriteExpLog --> HasLevelUp{"是否有升级发生?"}
HasLevelUp --> |否| EndOk["结束(返回成功)"]
HasLevelUp --> |是| WriteLevelLog["写入LEVEL_UP日志"]
WriteLevelLog --> TryEvolve["尝试进化"]
TryEvolve --> EndOk
```

图表来源
- [BeastServiceImpl.java:33-87](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L33-L87)

章节来源
- [BeastServiceImpl.java:68-87](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L68-L87)

### 进化流程与条件
- 当前实现：当神兽等级达到 10 且阶段小于 6 时，阶段 +1，并记录 EVOLVE 日志。
- 可扩展点：BeastEvolution 表可用于配置不同种类、阶段的进阶条件（如 requireLevel、requireExp、conditionType/Value），后续可在 evolve 方法中读取该配置进行动态判定。

```mermaid
flowchart TD
EStart(["进入 evolve"]) --> LoadBeast["加载神兽实体"]
LoadBeast --> CheckNull{"神兽存在?"}
CheckNull --> |否| EEndNoop["结束(无操作)"]
CheckNull --> |是| CheckCond{"level>=10 且 stage<6 ?"}
CheckCond --> |否| EEndOk["结束(不进化)"]
CheckCond --> |是| StageUp["stage+1"]
StageUp --> SaveBeast["保存神兽"]
SaveBeast --> WriteEvolveLog["写入EVOLVE日志"]
WriteEvolveLog --> EEndOk
```

图表来源
- [BeastServiceImpl.java:89-113](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L89-L113)

章节来源
- [BeastServiceImpl.java:89-113](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L89-L113)
- [BeastEvolution.java:1-31](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java#L1-L31)

### 成长日志记录与查询
- 记录时机
  - EXP：每次增加经验时记录变化前/后值与来源。
  - LEVEL_UP：发生升级时记录升级次数与来源。
  - EVOLVE：阶段提升时记录来源为“LEVEL_UP”。
- 查询方式
  - 可通过 BeastGrowthLogMapper 提供的标准查询能力，按 beastId、changeType、时间范围等进行筛选。
  - 建议在 Service 层封装分页与过滤方法，便于前端列表展示。

章节来源
- [BeastGrowthLog.java:1-27](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java#L1-L27)
- [BeastServiceImpl.java:47-65](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L47-L65)

### 与用户的关联关系与数据权限
- 当前设计以 classId 作为资源边界，所有查询与操作均围绕班级维度展开。
- 用户维度关联未在 beast-pet 中直接落地，建议在网关或认证过滤器中基于登录用户解析其所属班级，并在请求上下文中注入 classId，用于后续权限校验与数据隔离。

章节来源
- [BeastController.java:38-45](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L38-L45)
- [BeastServiceImpl.java:24-30](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L24-L30)

## 依赖关系分析
- 控制器依赖服务接口与排名服务。
- 服务实现依赖两个 Mapper 与自身事务能力。
- 实体继承通用基类，保证统一的审计与并发控制字段。

```mermaid
classDiagram
class BeastController {
+getById(id)
+getByClassId(classId)
+create(request)
+addExp(id, request)
+addExpByClassId(classId, request)
+rankList(top)
+classRank(classId)
}
class BeastService {
+getByClassId(classId)
+addExp(beastId, exp, source)
+evolve(beastId)
}
class BeastServiceImpl {
+getByClassId(classId)
+addExp(beastId, exp, source)
+evolve(beastId)
-checkLevelUp(beast)
-calculateExpForLevel(level)
}
class RankService {
+updateClassRank(classId, beastId, name, level, exp)
+getClassRankList(top)
+getClassRank(classId)
}
class Beast
class BeastGrowthLog
class BeastEvolution
class BaseEntity
BeastController --> BeastService : "调用"
BeastServiceImpl ..|> BeastService : "实现"
BeastServiceImpl --> BeastGrowthLog : "写日志"
BeastServiceImpl --> RankService : "更新排名"
Beast --|> BaseEntity
BeastGrowthLog --|> BaseEntity
BeastEvolution --|> BaseEntity
```

图表来源
- [BeastController.java:1-123](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L1-L123)
- [BeastService.java:1-14](file://beast-pet/src/main/java/com/campusbeast/pet/service/BeastService.java#L1-L14)
- [BeastServiceImpl.java:1-115](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L1-L115)
- [RankService.java:1-15](file://beast-pet/src/main/java/com/campusbeast/pet/service/RankService.java#L1-L15)
- [Beast.java:1-35](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java#L1-L35)
- [BeastGrowthLog.java:1-27](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java#L1-L27)
- [BeastEvolution.java:1-31](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java#L1-L31)
- [BaseEntity.java:1-30](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java#L1-L30)

## 性能与扩展性
- 经验计算复杂度：O(k)，k 为本次升级次数，通常很小；若未来引入更复杂的阈值表，可考虑缓存或查表法降低计算成本。
- 事务边界：addExp 与 evolve 使用事务，确保经验、等级、日志的一致性。
- 索引优化：数据库对 class_id、stage、level、beast_id、change_type 建立索引，利于按班级与日志查询。
- 扩展建议
  - 将进化条件从硬编码迁移至 BeastEvolution 配置表，支持多条件组合与差异化阈值。
  - 在 Service 层增加批量经验发放与幂等控制，避免重复提交导致重复升级。
  - 增加属性衰减/恢复定时任务，驱动 energy、health、happiness 的动态变化。

[本节为通用指导，无需源码引用]

## 故障排查指南
- 常见错误
  - 404 神兽不存在：检查传入 id 是否正确，确认未被逻辑删除。
  - 404 班级神兽不存在：确认 classId 是否存在对应的神兽记录。
  - 经验值为空或非法：校验请求体字段是否为空及正数。
- 定位要点
  - 查看 t_beast_growth_log 中的 changeType 与 before/after 值，确认经验与升级是否按预期记录。
  - 核对 calculateExpForLevel 的阈值是否符合期望，必要时调整公式或改为配置表驱动。
  - 观察 evolve 分支是否被触发，确认 level 与 stage 的边界条件。

章节来源
- [BeastController.java:29-45](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L29-L45)
- [BeastServiceImpl.java:33-113](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java#L33-L113)

## 结论
神兽服务已具备完整的创建、经验增长、升级与进化闭环，并通过成长日志保障可追溯性。当前以 classId 为资源边界，适合班级维度的养成玩法。后续建议将进化条件配置化、完善用户维度权限控制，并补充属性衰减/恢复等养成机制，以提升系统灵活性与可玩性。

[本节为总结，无需源码引用]

## 附录：接口清单与数据模型

### 接口清单
- 获取神兽详情
  - 方法：GET
  - 路径：/beast/{id}
  - 说明：根据 id 获取神兽信息，不存在抛 404。
- 按班级获取神兽
  - 方法：GET
  - 路径：/beast/class/{classId}
  - 说明：按班级获取唯一神兽，不存在抛 404。
- 创建神兽
  - 方法：POST
  - 路径：/beast
  - 请求体：CreateRequest（包含 classId、name、可选 species）
  - 说明：默认 stage=1、level=1、exp=0、energy=100、health=100、happiness=100、affinity=0。
- 增加经验（按神兽ID）
  - 方法：POST
  - 路径：/beast/{id}/exp
  - 请求体：AddExpRequest（包含 exp、可选 source）
  - 说明：内部执行升级判定与日志记录，成功后更新班级排名。
- 增加经验（按班级ID）
  - 方法：POST
  - 路径：/beast/class/{classId}/exp
  - 请求体：{ exp, source }
  - 说明：先按 classId 查找神兽，再执行经验增加与排名更新。
- 班级排行榜
  - 方法：GET
  - 路径：/beast/rank/list?top=50
  - 说明：返回班级内神兽排名列表。
- 单个班级排名
  - 方法：GET
  - 路径：/beast/rank/class/{classId}
  - 说明：返回指定班级的排名结果。

章节来源
- [BeastController.java:29-102](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java#L29-L102)
- [RankService.java:6-12](file://beast-pet/src/main/java/com/campusbeast/pet/service/RankService.java#L6-L12)

### 数据模型定义
- 神兽表 t_beast
  - 字段：id、class_id、name、species、stage、level、exp、energy、health、happiness、affinity、avatar、create_time、update_time、deleted、version
  - 索引：idx_class_id、idx_stage、idx_level
- 成长日志表 t_beast_growth_log
  - 字段：id、beast_id、change_type、change_value、before_value、after_value、source、remark、create_time、update_time、deleted、version
  - 索引：idx_beast_id、idx_change_type
- 进化配置表 t_beast_evolution
  - 字段：id、species、from_stage、to_stage、require_level、require_exp、condition_type、condition_value、target_name、target_avatar、create_time、update_time、deleted、version
  - 索引：idx_species、idx_from_stage

章节来源
- [init.sql:99-155](file://sql/init.sql#L99-L155)
- [init.sql:396-452](file://sql/init.sql#L396-L452)
- [init.sql:642-668](file://sql/init.sql#L642-L668)

### 调用示例（文本描述）
- 创建神兽
  - 请求：POST /beast
  - 请求体：{ classId: 1001, name: "小麒麟", species: "麒麟" }
  - 响应：返回创建成功的消息与新神兽对象
- 增加经验并触发升级/进化
  - 请求：POST /beast/{id}/exp
  - 请求体：{ exp: 150, source: "TASK_DAILY" }
  - 行为：经验累计→判断升级→记录日志→可能触发进化→更新班级排名
- 按班级增加经验
  - 请求：POST /beast/class/{classId}/exp
  - 请求体：{ exp: 80, source: "ACTIVITY_WEEKLY" }
  - 行为：同“增加经验”，但通过 classId 定位神兽

[本节为调用示例说明，无需源码引用]