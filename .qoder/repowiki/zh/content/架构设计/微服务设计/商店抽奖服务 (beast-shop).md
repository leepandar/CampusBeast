# 商店抽奖服务 (beast-shop)

<cite>
**本文引用的文件**   
- [ShopApplication.java](file://beast-shop/src/main/java/com/campusbeast/shop/ShopApplication.java)
- [application.yml](file://beast-shop/src/main/resources/application.yml)
- [bootstrap.yml](file://beast-shop/src/main/resources/bootstrap.yml)
- [Dockerfile](file://beast-shop/Dockerfile)
- [pom.xml](file://beast-shop/pom.xml)
- [LotteryController.java](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java)
- [ShopController.java](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java)
- [LotteryService.java](file://beast-shop/src/main/java/com/campusbeast/shop/service/LotteryService.java)
- [ShopService.java](file://beast-shop/src/main/java/com/campusbeast/shop/service/ShopService.java)
- [LotteryServiceImpl.java](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/LotteryServiceImpl.java)
- [ShopServiceImpl.java](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java)
- [LotteryConfig.java](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryConfig.java)
- [LotteryRecord.java](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryRecord.java)
- [ShopItem.java](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopItem.java)
- [ShopOrder.java](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopOrder.java)
- [LotteryConfigMapper.java](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/LotteryConfigMapper.java)
- [LotteryRecordMapper.java](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/LotteryRecordMapper.java)
- [ShopItemMapper.java](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/ShopItemMapper.java)
- [ShopOrderMapper.java](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/ShopOrderMapper.java)
- [docker-compose.yml](file://docker-compose.yml)
- [pom.xml](file://pom.xml)
</cite>

## 更新摘要
**变更内容**   
- 更新了服务端口配置信息，从8087改为8088
- 确认beast-shop服务已整合到主聚合工程中
- 更新了部署和容器化配置信息
- 修正了架构图中的端口信息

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
10. [附录：API 定义](#附录api-定义)

## 简介
本仓库的 beast-shop 模块提供"班级商店"和"班级抽奖"两大能力，面向校园场景中的学生、教师与管理者。商店支持商品上架、下单购买、库存扣减与虚拟商品自动发放；抽奖支持按概率配置奖品、记录抽奖结果并查询历史。服务基于 Spring Boot + MyBatis-Plus + MySQL 构建，并通过 Nacos 进行服务发现，使用 Sentinel 进行流量治理，暴露健康检查端点便于运维监控。**当前服务端口为8088，已整合到 CampusBeast 主聚合工程中统一管理。**

## 项目结构
beast-shop 采用典型的分层架构：控制器层负责 HTTP 接口与参数校验，服务层封装业务逻辑与事务控制，数据访问层通过 MyBatis-Plus 的 BaseMapper 操作数据库，实体层描述持久化模型。应用启动类启用服务发现扫描公共包以复用通用能力（如异常处理、响应封装等）。**作为主项目的子模块，beast-shop 继承了父工程的统一依赖管理和版本控制。**

```mermaid
graph TB
subgraph "CampusBeast 主项目"
subgraph "beast-shop 子模块"
A["ShopApplication<br/>应用入口"] --> B["LotteryController<br/>抽奖接口"]
A --> C["ShopController<br/>商店接口"]
B --> D["LotteryService / LotteryServiceImpl<br/>抽奖业务"]
C --> E["ShopService / ShopServiceImpl<br/>商店业务"]
D --> F["LotteryConfigMapper / LotteryRecordMapper<br/>数据访问"]
E --> G["ShopItemMapper / ShopOrderMapper<br/>数据访问"]
D -.-> H["MySQL<br/>t_lottery_config / t_lottery_record"]
E -.-> I["MySQL<br/>t_shop_item / t_shop_order"]
end
end
```

**图表来源**
- [ShopApplication.java:1-16](file://beast-shop/src/main/java/com/campusbeast/shop/ShopApplication.java#L1-L16)
- [LotteryController.java:1-116](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L1-L116)
- [ShopController.java:1-135](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L1-L135)
- [LotteryService.java:1-18](file://beast-shop/src/main/java/com/campusbeast/shop/service/LotteryService.java#L1-L18)
- [ShopService.java:1-20](file://beast-shop/src/main/java/com/campusbeast/shop/service/ShopService.java#L1-L20)
- [LotteryServiceImpl.java:1-98](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/LotteryServiceImpl.java#L1-L98)
- [ShopServiceImpl.java:1-97](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java#L1-L97)
- [LotteryConfigMapper.java:1-10](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/LotteryConfigMapper.java#L1-L10)
- [LotteryRecordMapper.java:1-10](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/LotteryRecordMapper.java#L1-L10)
- [ShopItemMapper.java:1-10](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/ShopItemMapper.java#L1-L10)
- [ShopOrderMapper.java:1-10](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/ShopOrderMapper.java#L1-L10)

**章节来源**
- [ShopApplication.java:1-16](file://beast-shop/src/main/java/com/campusbeast/shop/ShopApplication.java#L1-L16)
- [application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-L52)
- [pom.xml:36-49](file://pom.xml#L36-L49)

## 核心组件
- **应用入口与运行环境**
  - 启动类启用服务发现与公共包扫描，**端口8088**，连接本地 Nacos、MySQL、Redis，开启 Actuator 健康检查与日志级别设置。
- **控制器层**
  - 抽奖控制器：提供活动配置列表/详情/创建/更新、抽奖执行、按学生查询记录等接口。
  - 商店控制器：提供商品列表/详情/创建/更新/删除、购买、按学生或商品查询订单等接口。
- **服务层**
  - 抽奖服务：按班级获取活动、按概率抽取奖品、写入抽奖记录、按学生查询记录。
  - 商店服务：按班级获取商品、下单购买（含库存校验与扣减）、虚拟商品自动发放、查询订单。
- **数据访问层**
  - 四个 Mapper 均继承 BaseMapper，配合 LambdaQueryWrapper 完成条件查询与排序。
- **实体层**
  - 抽奖相关：活动配置、抽奖记录。
  - 商店相关：商品、订单。

**章节来源**
- [application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-L52)
- [bootstrap.yml:1-11](file://beast-shop/src/main/resources/bootstrap.yml#L1-L11)
- [Dockerfile:15](file://beast-shop/Dockerfile#L15)
- [docker-compose.yml:282-302](file://docker-compose.yml#L282-L302)
- [LotteryController.java:1-116](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L1-L116)
- [ShopController.java:1-135](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L1-L135)
- [LotteryService.java:1-18](file://beast-shop/src/main/java/com/campusbeast/shop/service/LotteryService.java#L1-L18)
- [ShopService.java:1-20](file://beast-shop/src/main/java/com/campusbeast/shop/service/ShopService.java#L1-L20)
- [LotteryServiceImpl.java:1-98](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/LotteryServiceImpl.java#L1-L98)
- [ShopServiceImpl.java:1-97](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java#L1-L97)
- [LotteryConfig.java:1-32](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryConfig.java#L1-L32)
- [LotteryRecord.java:1-24](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryRecord.java#L1-L24)
- [ShopItem.java:1-34](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopItem.java#L1-L34)
- [ShopOrder.java:1-28](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopOrder.java#L1-L28)

## 架构总览
beast-shop 作为 CampusBeast 主项目的子模块微服务，对外暴露 REST API，内部通过 MyBatis-Plus 访问 MySQL。服务注册到 Nacos，可被网关或其他服务调用。Sentinel 用于限流熔断，Actuator 暴露健康检查。**服务运行在8088端口，与其他服务形成完整的微服务生态。**

```mermaid
graph TB
Client["客户端/前端"] --> Gateway["网关(8080)"]
Gateway --> Shop["beast-shop 服务(8088)"]
Gateway --> AI["beast-ai 服务(8087)"]
Gateway --> User["beast-user 服务(8082)"]
Shop --> Nacos["Nacos 注册中心(8848)"]
AI --> Nacos
User --> Nacos
Shop --> DB["MySQL 数据库(3306)"]
AI --> DB
User --> DB
Shop --> Sentinel["Sentinel 控制台(可选)"]
AI --> Sentinel
Shop --> Actuator["Actuator 健康检查"]
AI --> Actuator
```

**图表来源**
- [application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-L52)
- [docker-compose.yml:256-302](file://docker-compose.yml#L256-L302)

## 详细组件分析

### 抽奖功能
- **关键流程**
  - 创建活动/更新活动：由控制器接收请求，构造实体后持久化。
  - 参与抽奖：校验活动存在且状态为开启，解析奖品 JSON 数组，按累计概率随机命中，写入抽奖记录。
  - 查询记录：按学生 ID 倒序返回。
- **数据结构**
  - 活动配置包含班级、名称、类型、消耗积分/金币、奖品 JSON、状态、时间范围等。
  - 抽奖记录包含学生、活动、奖品名/图标、是否中奖等。
- **复杂度与风险**
  - 抽奖算法为线性遍历累计概率，O(n)，n 为奖品数量；在奖品较多时可考虑前缀和+二分优化。
  - 当前未做并发保护，高并发下可能出现重复抽奖或超发风险，建议引入分布式锁或幂等键。

```mermaid
sequenceDiagram
participant C as "客户端"
participant LCtrl as "LotteryController"
participant LSvc as "LotteryServiceImpl"
participant LRec as "LotteryRecordMapper"
participant DB as "MySQL"
C->>LCtrl : POST "/lottery/draw" {studentId, configId}
LCtrl->>LSvc : draw(studentId, configId)
LSvc->>DB : 读取活动配置
DB-->>LSvc : 配置信息
LSvc->>LSvc : 校验状态/解析奖品JSON/概率计算
LSvc->>LRec : 插入抽奖记录
LRec->>DB : INSERT
DB-->>LRec : 成功
LSvc-->>LCtrl : 返回记录
LCtrl-->>C : R.success(record)
```

**图表来源**
- [LotteryController.java:71-75](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L71-L75)
- [LotteryServiceImpl.java:40-87](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/LotteryServiceImpl.java#L40-L87)
- [LotteryRecordMapper.java:1-10](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/LotteryRecordMapper.java#L1-L10)

```mermaid
flowchart TD
Start(["进入抽奖"]) --> LoadCfg["加载活动配置"]
LoadCfg --> CheckStatus{"活动状态=开启?"}
CheckStatus --> |否| ErrClosed["抛出错误: 活动已关闭"]
CheckStatus --> |是| ParsePrizes["解析奖品JSON数组"]
ParsePrizes --> PrizesEmpty{"奖品为空?"}
PrizesEmpty --> |是| ErrEmpty["抛出错误: 奖品配置为空"]
PrizesEmpty --> |否| Roll["生成随机数并累计概率命中"]
Roll --> BuildRecord["构造抽奖记录(含是否中奖)"]
BuildRecord --> Save["写入抽奖记录"]
Save --> End(["返回记录"])
ErrClosed --> End
ErrEmpty --> End
```

**图表来源**
- [LotteryServiceImpl.java:40-87](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/LotteryServiceImpl.java#L40-L87)

**章节来源**
- [LotteryController.java:26-80](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L26-L80)
- [LotteryService.java:9-17](file://beast-shop/src/main/java/com/campusbeast/shop/service/LotteryService.java#L9-L17)
- [LotteryServiceImpl.java:31-95](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/LotteryServiceImpl.java#L31-L95)
- [LotteryConfig.java:1-32](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryConfig.java#L1-L32)
- [LotteryRecord.java:1-24](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryRecord.java#L1-L24)

### 商店功能
- **关键流程**
  - 商品管理：按班级列出商品、创建/更新/删除商品。
  - 购买流程：校验商品存在与上架状态、库存充足，创建订单，扣减库存；若为虚拟商品则自动发放并标记完成。
  - 订单查询：按学生或商品查询订单列表。
- **数据结构**
  - 商品包含班级、名称、描述、图标、价格、库存、类型、虚拟内容、状态、排序等。
  - 订单包含学生、商品、商品名、数量、总价、状态、发放信息等。
- **复杂度与风险**
  - 购买流程涉及库存扣减与订单落库，当前实现为顺序更新，存在并发超卖风险，建议引入乐观锁或分布式锁。
  - 虚拟商品自动发放仅更新订单状态与发放信息，后续可扩展为事件驱动异步发放。

```mermaid
sequenceDiagram
participant C as "客户端"
participant SCtrl as "ShopController"
participant SSvc as "ShopServiceImpl"
participant ItemM as "ShopItemMapper"
participant OrderM as "ShopOrderMapper"
participant DB as "MySQL"
C->>SCtrl : POST "/shop/buy" {studentId, itemId, quantity}
SCtrl->>SSvc : buyItem(studentId, itemId, quantity)
SSvc->>DB : 读取商品信息
DB-->>SSvc : 商品信息
SSvc->>SSvc : 校验状态/库存/计算总价
SSvc->>OrderM : 插入订单
OrderM->>DB : INSERT
DB-->>OrderM : 成功
alt 有库存限制
SSvc->>DB : 扣减库存
DB-->>SSvc : 成功
end
alt 虚拟商品
SSvc->>DB : 更新订单为已发放
DB-->>SSvc : 成功
end
SSvc-->>SCtrl : 返回订单
SCtrl-->>C : R.success(order)
```

**图表来源**
- [ShopController.java:81-85](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L81-L85)
- [ShopServiceImpl.java:37-78](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java#L37-L78)
- [ShopItemMapper.java:1-10](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/ShopItemMapper.java#L1-L10)
- [ShopOrderMapper.java:1-10](file://beast-shop/src/main/java/com/campusbeast/shop/mapper/ShopOrderMapper.java#L1-L10)

```mermaid
flowchart TD
Start(["进入购买"]) --> LoadItem["读取商品"]
LoadItem --> CheckExist{"商品存在?"}
CheckExist --> |否| ErrItem["抛出错误: 商品不存在"]
CheckExist --> |是| CheckStatus{"商品上架?"}
CheckStatus --> |否| ErrOff["抛出错误: 商品已下架"]
CheckStatus --> |是| CheckStock{"库存充足?"}
CheckStock --> |否| ErrStock["抛出错误: 库存不足"]
CheckStock --> |是| CreateOrder["创建订单(待发放)"]
CreateOrder --> Deduct{"是否有限制库存?"}
Deduct --> |是| UpdateStock["扣减库存"]
Deduct --> |否| VirtualCheck{"是否虚拟商品?"}
UpdateStock --> VirtualCheck
VirtualCheck --> |是| AutoDeliver["自动发放并更新订单"]
VirtualCheck --> |否| Done(["返回订单"])
AutoDeliver --> Done
ErrItem --> Done
ErrOff --> Done
ErrStock --> Done
```

**图表来源**
- [ShopServiceImpl.java:37-78](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java#L37-L78)

**章节来源**
- [ShopController.java:26-95](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L26-L95)
- [ShopService.java:9-19](file://beast-shop/src/main/java/com/campusbeast/shop/service/ShopService.java#L9-L19)
- [ShopServiceImpl.java:27-94](file://beast-shop/src/main/java/com/campusbeast/shop/service/impl/ShopServiceImpl.java#L27-L94)
- [ShopItem.java:1-34](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopItem.java#L1-L34)
- [ShopOrder.java:1-28](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopOrder.java#L1-L28)

### 实体与数据模型
```mermaid
erDiagram
LOTTERY_CONFIG {
bigint id PK
bigint class_id
string name
string lottery_type
int cost_score
int cost_coin
text prizes
int status
string start_time
string end_time
timestamp create_time
timestamp update_time
tinyint deleted
}
LOTTERY_RECORD {
bigint id PK
bigint student_id
bigint config_id
string prize_name
string prize_icon
tinyint is_won
timestamp create_time
timestamp update_time
tinyint deleted
}
SHOP_ITEM {
bigint id PK
bigint class_id
string name
text description
string icon
int price
int stock
string item_type
text virtual_content
int status
int sort_order
timestamp create_time
timestamp update_time
tinyint deleted
}
SHOP_ORDER {
bigint id PK
bigint student_id
bigint item_id
string item_name
int quantity
int total_price
int status
text deliver_info
timestamp create_time
timestamp update_time
tinyint deleted
}
```

**图表来源**
- [LotteryConfig.java:1-32](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryConfig.java#L1-L32)
- [LotteryRecord.java:1-24](file://beast-shop/src/main/java/com/campusbeast/shop/entity/LotteryRecord.java#L1-L24)
- [ShopItem.java:1-34](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopItem.java#L1-L34)
- [ShopOrder.java:1-28](file://beast-shop/src/main/java/com/campusbeast/shop/entity/ShopOrder.java#L1-L28)

## 依赖关系分析
- **包扫描与公共能力**
  - 启动类将 com.campusbeast.common 纳入扫描范围，以便复用通用异常处理、统一响应体等能力。
- **服务间通信**
  - 当前 shop 模块未直接依赖其他服务的 Feign 客户端；如需扣减用户积分/金币，可在未来引入 User/Pet 等服务的 Feign 调用。
- **外部依赖**
  - Nacos 服务发现、MySQL 数据源、Redis（已配置但未在本模块代码中使用）、Sentinel 控制台、Actuator 健康检查。
- **Maven 集成**
  - 作为 CampusBeast 主项目的子模块，继承父工程的依赖管理和版本控制，确保统一的依赖版本。

```mermaid
graph LR
App["ShopApplication"] --> Common["com.campusbeast.common<br/>公共能力"]
App --> Controllers["Controllers"]
Controllers --> Services["Services"]
Services --> Mappers["MyBatis-Plus Mappers"]
Mappers --> DB["MySQL"]
App --> Nacos["Nacos 注册中心"]
App --> Sentinel["Sentinel 控制台"]
App --> Actuator["Actuator 健康检查"]
ParentPOM["CampusBeast 父工程"] --> ShopModule["beast-shop 子模块"]
ShopModule --> ParentPOM
```

**图表来源**
- [ShopApplication.java:1-16](file://beast-shop/src/main/java/com/campusbeast/shop/ShopApplication.java#L1-L16)
- [application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-L52)
- [pom.xml:7-11](file://beast-shop/pom.xml#L7-L11)
- [pom.xml:36-49](file://pom.xml#L36-L49)

**章节来源**
- [ShopApplication.java:1-16](file://beast-shop/src/main/java/com/campusbeast/shop/ShopApplication.java#L1-L16)
- [application.yml:1-52](file://beast-shop/src/main/resources/application.yml#L1-L52)
- [pom.xml:19-92](file://beast-shop/pom.xml#L19-L92)
- [pom.xml:36-49](file://pom.xml#L36-L49)

## 性能与扩展性
- **抽奖概率计算**
  - 当前为线性累计概率 O(n)，奖品数量较大时建议改为前缀和+二分查找，降低单次抽奖耗时。
- **并发与一致性**
  - 购买流程缺少并发保护，可能引发超卖；建议引入分布式锁或基于版本的乐观锁（例如增加版本号字段）保障库存一致性。
  - 抽奖接口在高并发下建议增加幂等键（如 studentId+configId+时间窗口），避免重复提交。
- **缓存与热点**
  - 商品列表可按班级维度加读缓存（如 Redis），减少频繁查询；注意缓存失效策略与一致性。
- **异步与解耦**
  - 虚拟商品发放可改为消息队列异步处理，提升主链路吞吐。
- **可观测性**
  - 利用 Actuator 暴露健康检查；结合 Sentinel 对热点接口（如抽奖、购买）进行限流与降级。
- **容器化部署**
  - 服务支持 Docker 容器化部署，端口映射为8088，便于在 Kubernetes 或 Docker Compose 环境中编排。

## 故障排查指南
- **常见错误码与提示**
  - 404 资源不存在：活动/商品不存在时抛出业务异常。
  - 400 业务错误：活动关闭、奖品配置为空、商品已下架、库存不足等。
- **定位步骤**
  - 查看接口入参与返回值，确认请求参数是否符合校验规则。
  - 检查数据库对应表记录是否存在、状态是否正确。
  - 关注日志输出，定位抛错位置与上下文信息。
- **配置与环境**
  - 确认 Nacos、MySQL、Redis 连通性与命名空间/分组配置正确。
  - 检查 Actuator 健康端点是否正常返回。
  - **验证服务端口配置：确保 application.yml 中端口设置为8088，与 Dockerfile 和 docker-compose.yml 保持一致。**
- **端口冲突排查**
  - 如果8088端口被占用，检查是否有其他服务冲突。
  - 确认防火墙规则允许8088端口访问。

**章节来源**
- [LotteryController.java:31-38](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L31-L38)
- [LotteryController.java:56-69](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L56-L69)
- [ShopController.java:32-39](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L32-L39)
- [ShopController.java:58-73](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L58-L73)
- [application.yml:40-48](file://beast-shop/src/main/resources/application.yml#L40-L48)
- [Dockerfile:15](file://beast-shop/Dockerfile#L15)
- [docker-compose.yml:295-296](file://docker-compose.yml#L295-L296)

## 结论
beast-shop 提供了完整的班级商店与抽奖能力，结构清晰、职责分明。**作为 CampusBeast 主项目的子模块，服务已整合到统一的项目结构中，端口配置为8088，便于容器化部署和服务发现。** 当前版本满足基础业务需求，但在高并发一致性与性能优化方面仍有改进空间。建议在后续迭代中引入并发控制、缓存与异步化改造，并结合 Sentinel 与监控体系完善稳定性与可观测性。

## 附录：API 定义
- **抽奖接口**
  - GET /lottery/config/list?classId=...
  - GET /lottery/config/{id}
  - POST /lottery/config
  - PUT /lottery/config/{id}
  - POST /lottery/draw
  - GET /lottery/record/student/{studentId}
- **商店接口**
  - GET /shop/item/list?classId=...
  - GET /shop/item/{id}
  - POST /shop/item
  - PUT /shop/item/{id}
  - DELETE /shop/item/{id}
  - POST /shop/buy
  - GET /shop/order/student/{studentId}
  - GET /shop/order/item/{itemId}

**章节来源**
- [LotteryController.java:26-80](file://beast-shop/src/main/java/com/campusbeast/shop/controller/LotteryController.java#L26-L80)
- [ShopController.java:26-95](file://beast-shop/src/main/java/com/campusbeast/shop/controller/ShopController.java#L26-L95)