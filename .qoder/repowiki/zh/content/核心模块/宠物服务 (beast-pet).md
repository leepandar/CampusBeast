# 宠物服务 (beast-pet)

<cite>
**本文引用的文件**
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [BeastEvolution.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java)
- [BeastGrowthLog.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java)
- [BeastService.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/BeastService.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [init.sql](file://sql/init.sql)
- [PetFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [AiService.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java)
- [AiServiceImpl.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与并发](#性能与并发)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：API 使用示例](#附录api-使用示例)

## 简介
本文件为 CampusBeast 宠物服务（beast-pet）的综合技术文档，聚焦神兽实体 Beasts 的属性体系、成长机制、进化系统、成长日志记录、经验值与等级算法、API 接口用法、数据同步策略与并发控制，以及与 AI 交互的集成方式。文档以代码级事实为依据，辅以可视化图示，帮助开发者快速理解并扩展神兽养成能力。

## 项目结构
beast-pet 模块采用分层架构：控制器层暴露 REST API，服务层封装业务逻辑（经验获取、升级、进化、日志），数据访问层通过 MyBatis-Plus Mapper 操作数据库；实体模型定义在 entity 包中，基础字段由 common 模块的 BaseEntity 提供。

```mermaid
graph TB
subgraph "beast-pet"
C["BeastController<br/>REST 接口"] --> S["BeastServiceImpl<br/>业务实现"]
S --> M1["BeastMapper"]
S --> M2["BeastGrowthLogMapper"]
S --> M3["BeastEvolutionMapper"]
E1["Beast"]
E2["BeastGrowthLog"]
E3["BeastEvolution"]
S --> E1
S --> E2
S --> E3
end
subgraph "common"
B["BaseEntity<br/>通用字段"]
end
E1 --> B
E2 --> B
E3 --> B
```

图表来源
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [BeastGrowthLog.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java)
- [BeastEvolution.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)

章节来源
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [BeastGrowthLog.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java)
- [BeastEvolution.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)

## 核心组件
- 神兽实体 Beast：承载班级关联、名称、种类、阶段、等级、经验、精力、健康、快乐、亲密度、头像等属性。
- 进化配置 BeastEvolution：描述某一种族从某阶段的进化目标、要求等级/经验、条件类型与值、以及进化后的名称与头像。
- 成长日志 BeastGrowthLog：记录每次变化（EXP、LEVEL_UP、EVOLVE）的变化值、前后值、来源与备注。
- 服务层 BeastService/Impl：实现经验增加、升级判定、自动尝试进化、查询成长日志与进化路径。
- 控制器层 BeastController：对外暴露创建、加经验、查询日志、查询进化路径等接口。
- 基础实体 BaseEntity：统一主键、时间戳、逻辑删除、乐观锁版本字段。

章节来源
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [BeastEvolution.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java)
- [BeastGrowthLog.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java)
- [BeastService.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/BeastService.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)

## 架构总览
beast-pet 作为独立微服务，提供 REST API 并通过 Feign 与其他服务交互（如任务、用户、AI）。数据库表结构与实体一一对应，关键索引用于高效查询。

```mermaid
graph TB
Client["客户端/网关"] --> BP["beast-pet 服务"]
BP --> DB[("MySQL")]
BP -.-> FEIGN_PET["PetFeignClient<br/>跨服务调用"]
BP -.-> FEIGN_AI["AiFeignClient<br/>AI 生成"]
subgraph "数据库表"
T1["t_beast"]
T2["t_beast_growth_log"]
T3["t_beast_evolution"]
end
BP --> T1
BP --> T2
BP --> T3
```

图表来源
- [init.sql](file://sql/init.sql)
- [PetFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)

## 详细组件分析

### 神兽实体与属性系统
- 属性说明
  - classId：所属班级标识，便于按班级聚合与排名。
  - name/species：名称与种类，用于展示与进化匹配。
  - stage/level/exp：阶段、等级、经验，构成成长主线。
  - energy/health/happiness/affinity：精力、健康、快乐、亲密度，可用于后续玩法扩展。
  - avatar：头像资源地址。
- 基础字段
  - id/createTime/updateTime/deleted/version 由 BaseEntity 提供，支持分布式 ID、审计字段、逻辑删除与乐观锁。

```mermaid
classDiagram
class BaseEntity {
+Long id
+LocalDateTime createTime
+LocalDateTime updateTime
+Integer deleted
+Integer version
}
class Beast {
+Long classId
+String name
+String species
+Integer stage
+Integer level
+Long exp
+Integer energy
+Integer health
+Integer happiness
+Integer affinity
+String avatar
}
class BeastEvolution {
+String species
+Integer fromStage
+Integer toStage
+Integer requireLevel
+Long requireExp
+String conditionType
+String conditionValue
+String targetName
+String targetAvatar
}
class BeastGrowthLog {
+Long beastId
+String changeType
+Integer changeValue
+Integer beforeValue
+Integer afterValue
+String source
+String remark
}
Beast --|> BaseEntity
BeastEvolution --|> BaseEntity
BeastGrowthLog --|> BaseEntity
```

图表来源
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [BeastEvolution.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastEvolution.java)
- [BeastGrowthLog.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/BeastGrowthLog.java)

章节来源
- [Beast.java](file://beast-pet/src/main/java/com/campusbeast/pet/entity/Beast.java)
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)

### 成长日志记录机制与历史追踪
- 触发点
  - 经验增加：记录 EXP 日志，包含变化值与前后值。
  - 等级提升：记录 LEVEL_UP 日志，包含升级次数与前后等级。
  - 进化：记录 EVOLVE 日志，包含阶段变化与备注。
- 查询
  - 按神兽 ID 倒序返回最近日志，便于前端渲染成长轨迹。

```mermaid
sequenceDiagram
participant C as "客户端"
participant Ctrl as "BeastController"
participant Svc as "BeastServiceImpl"
participant Log as "BeastGrowthLogMapper"
participant Ev as "BeastEvolutionMapper"
C->>Ctrl : POST /beast/{id}/exp {exp, source}
Ctrl->>Svc : addExp(id, exp, source)
Svc->>Svc : checkLevelUp()
alt 有升级
Svc->>Log : 插入 LEVEL_UP 日志
Svc->>Svc : evolve(id)
Svc->>Ev : 查询可用进化规则
alt 满足进化
Svc->>Log : 插入 EVOLVE 日志
end
else 无升级
Svc->>Log : 插入 EXP 日志
end
Svc-->>Ctrl : 完成
Ctrl-->>C : 返回结果
```

图表来源
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)

章节来源
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)

### 进化系统实现与条件判断
- 数据来源：t_beast_evolution 配置表，按 species/from_stage 筛选，结合 require_level/require_exp 进行阈值判断。
- 选择策略：当存在多条可进化路径时，优先选择 to_stage 最大的目标（即最高阶段）。
- 效果：更新 stage，可选覆盖 name/avatar，并写入 EVOLVE 日志。

```mermaid
flowchart TD
Start(["开始"]) --> Load["读取当前神兽(stage, level, exp, species)"]
Load --> Query["查询 t_beast_evolution<br/>species=当前种<br/>from_stage=当前阶段<br/>require_level<=当前等级<br/>require_exp<=当前经验"]
Query --> HasRule{"是否找到规则?"}
HasRule --> |否| EndNo["结束(不进化)"]
HasRule --> |是| Apply["更新 stage 为目标阶段<br/>可选更新 name/avatar"]
Apply --> Log["写入 EVOLVE 日志"]
Log --> EndYes["结束(已进化)"]
```

图表来源
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [init.sql](file://sql/init.sql)

章节来源
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [init.sql](file://sql/init.sql)

### 经验值积累与等级提升算法
- 经验累计：addExp 将经验累加后持久化，并记录 EXP 日志。
- 升级判定：循环扣除下一等级所需经验，直至不足，计算升级次数。
- 升级阈值：下一等级所需经验 = 100 × 1.5^(当前等级)。

```mermaid
flowchart TD
A["输入: 当前等级L, 当前经验E"] --> B["计算下一等级所需: F(L+1)=100*1.5^(L)"]
B --> C{"E >= F(L+1) ?"}
C --> |是| D["E = E - F(L+1); L = L + 1; 计数+1"]
D --> C
C --> |否| E["输出: 新等级L, 剩余经验E, 升级次数"]
```

图表来源
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)

章节来源
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)

### 数据模型与索引设计
- 表结构
  - t_beast：存储神兽主体信息，含 class_id/name/species/stage/level/exp/energy/health/happiness/affinity/avatar 等。
  - t_beast_growth_log：记录成长事件，含 beast_id/change_type/change_value/before_value/after_value/source/remark。
  - t_beast_evolution：配置进化规则，含 species/from_stage/to_stage/require_level/require_exp/condition_type/condition_value/target_name/target_avatar。
- 索引
  - t_beast：idx_class_id、idx_stage、idx_level，加速按班级与阶段/等级的查询。
  - t_beast_growth_log：idx_beast_id、idx_change_type，加速按神兽与类型的检索。
  - t_beast_evolution：idx_species、idx_from_stage，加速按种族与阶段查找。

章节来源
- [init.sql](file://sql/init.sql)

### 与 AI 交互集成与个性化培养建议
- 交互入口
  - 其他服务可通过 AiFeignClient 调用 beast-ai 的文本/图片生成接口。
  - beast-ai 内部通过 RestTemplate 调用外部大模型，失败时返回兜底文案。
- 个性化建议思路（概念性）
  - 基于 Beast 当前属性（stage/level/exp/affinity 等）与近期日志（changeType/source）构建提示词，交由 AI 生成“下一步培养建议”（例如优先提升亲密度或专注任务获取经验）。
  - 该部分为扩展方案，可在现有 Controller/Service 中新增方法，组合 AI 能力输出。

```mermaid
sequenceDiagram
participant Other as "其他服务"
participant Feign as "AiFeignClient"
participant AI as "AiServiceImpl"
participant Ext as "外部大模型"
Other->>Feign : POST /ai/generate-story {prompt}
Feign->>AI : generateStoryResponse(prompt)
AI->>Ext : HTTP 请求
Ext-->>AI : 响应内容
AI-->>Feign : 文本结果
Feign-->>Other : R<String>
```

图表来源
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [AiService.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java)
- [AiServiceImpl.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java)

章节来源
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [AiService.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/AiService.java)
- [AiServiceImpl.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java)

## 依赖关系分析
- 模块内依赖
  - BeastController 依赖 BeastService 与 RankService（排名相关，非本文重点）。
  - BeastServiceImpl 依赖三个 Mapper：BeastMapper、BeastGrowthLogMapper、BeastEvolutionMapper。
- 跨服务依赖
  - PetFeignClient：被其他服务用来调用 beast-pet 的接口（如按班级获取神兽、按班级加经验）。
  - AiFeignClient：被其他服务用来调用 beast-ai 的生成能力。

```mermaid
graph LR
Ctrl["BeastController"] --> Svc["BeastServiceImpl"]
Svc --> M1["BeastMapper"]
Svc --> M2["BeastGrowthLogMapper"]
Svc --> M3["BeastEvolutionMapper"]
Other["其他服务"] --> PF["PetFeignClient"]
Other --> AF["AiFeignClient"]
PF --> Ctrl
AF --> AI["AiServiceImpl"]
```

图表来源
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [PetFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)
- [AiServiceImpl.java](file://beast-ai/src/main/java/com/campusbeast/ai/service/impl/AiServiceImpl.java)

章节来源
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [PetFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/PetFeignClient.java)
- [AiFeignClient.java](file://beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClient.java)

## 性能与并发
- 事务边界
  - addExp 与 evolve 均标注事务注解，确保经验、日志、进化的原子性。
- 并发安全
  - 实体继承 BaseEntity 的 version 字段，配合 MyBatis-Plus 乐观锁，避免高并发下覆盖写。
  - 建议在热点场景引入本地缓存（如 Redis）缓存进化配置与等级阈值，减少数据库压力。
- 查询优化
  - 利用已有索引（class_id、stage、level、beast_id、change_type、species、from_stage）进行分页与过滤。
  - 对高频查询（如按 classId 获取神兽）可增加二级缓存。

章节来源
- [BaseEntity.java](file://beast-common/src/main/java/com/campusbeast/common/entity/BaseEntity.java)
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [init.sql](file://sql/init.sql)

## 故障排查指南
- 常见问题
  - 经验未生效：检查 addExp 的事务是否提交、日志是否写入、是否存在负数经验或越界。
  - 未触发升级：核对 calculateExpForLevel 公式与数据库 level/exp 一致性。
  - 未触发进化：确认 t_beast_evolution 配置是否正确（species/from_stage/require_level/require_exp），以及排序策略是否符合预期。
  - 日志缺失：确认各分支均插入对应日志（EXP/LEVEL_UP/EVOLVE）。
- 定位手段
  - 查看增长日志 getGrowthLogs 接口返回，定位变更链路。
  - 查看进化路径 getEvolutionPath 接口，校验配置表数据。
  - 开启服务日志，关注进化成功日志输出。

章节来源
- [BeastServiceImpl.java](file://beast-pet/src/main/java/com/campusbeast/pet/service/impl/BeastServiceImpl.java)
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)

## 结论
beast-pet 围绕“神兽实体—成长日志—进化配置”构建了可扩展的养成体系。通过清晰的层级划分、事务保障与乐观锁，保证了数据一致性与并发安全。未来可在属性计算、AI 个性化建议、排行榜与多端同步方面持续增强。

## 附录：API 使用示例
以下示例基于现有控制器接口，供调用方参考。

- 创建神兽
  - 方法：POST /beast
  - 请求体：{ classId, name, species }
  - 说明：默认 stage=1、level=1、exp=0、energy=100、health=100、happiness=100、affinity=0
- 按 ID 增加经验
  - 方法：POST /beast/{id}/exp
  - 请求体：{ exp, source }
  - 行为：更新经验、可能升级、尝试进化、写入日志
- 按班级增加经验
  - 方法：POST /beast/class/{classId}/exp
  - 请求体：{ exp, source }
  - 行为：先按 classId 查找神兽，再执行与上相同的流程
- 查询成长日志
  - 方法：GET /beast/{id}/growth-logs
  - 返回：按创建时间倒序的成长日志列表
- 查询进化路径
  - 方法：GET /beast/evolution/{species}
  - 返回：指定种族的进化配置列表（按 from_stage 升序）

章节来源
- [BeastController.java](file://beast-pet/src/main/java/com/campusbeast/pet/controller/BeastController.java)