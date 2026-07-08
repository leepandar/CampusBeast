# Docker容器化部署

<cite>
**本文引用的文件**   
- [README.md](file://README.md)
- [pom.xml](file://pom.xml)
- [beast-gateway/pom.xml](file://beast-gateway/pom.xml)
- [beast-auth/pom.xml](file://beast-auth/pom.xml)
- [beast-user/pom.xml](file://beast-user/pom.xml)
- [beast-class/pom.xml](file://beast-class/pom.xml)
- [beast-pet/pom.xml](file://beast-pet/pom.xml)
- [beast-task/pom.xml](file://beast-task/pom.xml)
- [beast-story/pom.xml](file://beast-story/pom.xml)
- [beast-ai/pom.xml](file://beast-ai/pom.xml)
- [beast-common/pom.xml](file://beast-common/pom.xml)
- [beast-gateway/src/main/resources/application.yml](file://beast-gateway/src/main/resources/application.yml)
- [beast-auth/src/main/resources/application.yml](file://beast-auth/src/main/resources/application.yml)
- [beast-user/src/main/resources/application.yml](file://beast-user/src/main/resources/application.yml)
- [beast-class/src/main/resources/application.yml](file://beast-class/src/main/resources/application.yml)
- [beast-pet/src/main/resources/application.yml](file://beast-pet/src/main/resources/application.yml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向CampusBeast微服务系统，提供完整的Docker容器化与编排部署方案。内容覆盖：
- 为每个微服务模块编写Dockerfile的最佳实践（基础镜像、依赖安装、应用打包、启动配置）
- 多阶段构建优化镜像体积
- 使用docker-compose统一编排所有服务
- 环境变量、数据卷挂载、网络等容器化最佳实践
- 镜像仓库管理与版本控制策略
- 健康检查与重启策略配置

## 项目结构
CampusBeast采用Spring Cloud微服务架构，包含网关、认证、用户、班级、神兽、任务、剧情、AI以及公共模块。各服务通过Nacos进行注册与配置，使用MySQL与Redis作为持久化与缓存支撑。

```mermaid
graph TB
subgraph "外部依赖"
Nacos["Nacos(注册/配置)"]
MySQL["MySQL 8.x"]
Redis["Redis 7.x"]
end
subgraph "微服务"
GW["beast-gateway(8080)"]
Auth["beast-auth(8081)"]
User["beast-user(8082)"]
ClassS["beast-class(8083)"]
Pet["beast-pet(8084)"]
Task["beast-task(8085)"]
Story["beast-story(8086)"]
AI["beast-ai(8087)"]
Common["beast-common(公共库)"]
end
Client["客户端/小程序"] --> GW
GW --> Auth
GW --> User
GW --> ClassS
GW --> Pet
GW --> Task
GW --> Story
GW --> AI
Auth --> Nacos
User --> Nacos
ClassS --> Nacos
Pet --> Nacos
Task --> Nacos
Story --> Nacos
AI --> Nacos
Auth --> MySQL
User --> MySQL
ClassS --> MySQL
Pet --> MySQL
Task --> MySQL
Story --> MySQL
AI --> MySQL
Auth --> Redis
ClassS --> Redis
Pet --> Redis
Task --> Redis
Story --> Redis
```

图表来源
- [README.md:57-77](file://README.md#L57-L77)
- [beast-gateway/src/main/resources/application.yml:1-99](file://beast-gateway/src/main/resources/application.yml#L1-L99)
- [beast-auth/src/main/resources/application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)
- [beast-user/src/main/resources/application.yml:1-50](file://beast-user/src/main/resources/application.yml#L1-L50)
- [beast-class/src/main/resources/application.yml:1-51](file://beast-class/src/main/resources/application.yml#L1-L51)
- [beast-pet/src/main/resources/application.yml:1-51](file://beast-pet/src/main/resources/application.yml#L1-L51)

章节来源
- [README.md:57-77](file://README.md#L57-L77)

## 核心组件
- 网关(beast-gateway)：统一入口，路由到各业务服务，集成Sentinel与Sa-Token校验。
- 认证(beast-auth)：登录鉴权、令牌管理，依赖Redis与数据库。
- 用户(beast-user)、班级(beast-class)、神兽(beast-pet)、任务(beast-task)、剧情(beast-story)、AI(beast-ai)：各自业务域，均通过Feign/Nacos交互。
- 公共(beast-common)：通用工具、异常处理、响应封装、Feign客户端定义。

章节来源
- [beast-gateway/pom.xml:1-61](file://beast-gateway/pom.xml#L1-L61)
- [beast-auth/pom.xml:1-79](file://beast-auth/pom.xml#L1-L79)
- [beast-user/pom.xml:1-66](file://beast-user/pom.xml#L1-L66)
- [beast-class/pom.xml:1-62](file://beast-class/pom.xml#L1-L62)
- [beast-pet/pom.xml:1-62](file://beast-pet/pom.xml#L1-L62)
- [beast-task/pom.xml:1-62](file://beast-task/pom.xml#L1-L62)
- [beast-story/pom.xml:1-66](file://beast-story/pom.xml#L1-L66)
- [beast-ai/pom.xml:1-54](file://beast-ai/pom.xml#L1-L54)
- [beast-common/pom.xml:1-52](file://beast-common/pom.xml#L1-L52)

## 架构总览
下图展示从客户端到网关再到具体服务的请求路径，以及网关对下游服务的负载均衡与熔断降级能力。

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "网关(beast-gateway)"
participant A as "认证服务(beast-auth)"
participant U as "用户服务(beast-user)"
participant DB as "MySQL"
participant R as "Redis"
C->>G : "HTTP /api/auth/**"
G->>A : "转发并StripPrefix"
A->>R : "读写Token/会话"
A->>DB : "读取用户信息"
A-->>G : "返回鉴权结果"
G-->>C : "响应"
```

图表来源
- [beast-gateway/src/main/resources/application.yml:23-33](file://beast-gateway/src/main/resources/application.yml#L23-L33)
- [beast-auth/src/main/resources/application.yml:13-24](file://beast-auth/src/main/resources/application.yml#L13-L24)

## 详细组件分析

### 构建与镜像策略（多阶段构建）
目标：最小化最终镜像体积，提升拉取与启动速度。推荐在每个服务目录下放置独立Dockerfile，遵循以下原则：
- 基础镜像选择
  - 运行时镜像：优先选用eclipse-temurin:21-jre-alpine或distroless/java21，以减小体积与安全面。
  - 构建镜像：使用eclipse-temurin:21-jdk-alpine，开启Maven本地缓存层以提升重复构建速度。
- 多阶段构建步骤
  - 阶段一“构建”：复制源码与pom，执行maven编译与测试，输出fat jar。
  - 阶段二“运行”：仅拷贝jar与必要资源，设置时区、JVM参数与健康检查。
- 关键优化点
  - 利用Docker层缓存：先复制pom再复制源码，避免无关变更导致全量重建。
  - 排除无用依赖：根pom已排除lombok到运行时，确保产物精简。
  - 非root用户运行：增强安全性。
  - 只读文件系统：将日志写入可写卷或stdout/stderr，便于收集。
- 示例路径参考（不含代码内容）
  - 网关服务Dockerfile路径：[beast-gateway/Dockerfile](file://beast-gateway/Dockerfile)
  - 认证服务Dockerfile路径：[beast-auth/Dockerfile](file://beast-auth/Dockerfile)
  - 用户服务Dockerfile路径：[beast-user/Dockerfile](file://beast-user/Dockerfile)
  - 班级服务Dockerfile路径：[beast-class/Dockerfile](file://beast-class/Dockerfile)
  - 神兽服务Dockerfile路径：[beast-pet/Dockerfile](file://beast-pet/Dockerfile)
  - 任务服务Dockerfile路径：[beast-task/Dockerfile](file://beast-task/Dockerfile)
  - 剧情服务Dockerfile路径：[beast-story/Dockerfile](file://beast-story/Dockerfile)
  - AI服务Dockerfile路径：[beast-ai/Dockerfile](file://beast-ai/Dockerfile)

章节来源
- [pom.xml:173-198](file://pom.xml#L173-L198)

### 环境变量与配置注入
建议将所有易变配置通过环境变量注入，避免硬编码。结合现有application.yml中的默认值，推荐在容器启动时覆盖如下变量：
- 通用
  - SPRING_PROFILES_ACTIVE：环境标识（dev/test/prod）
  - JAVA_OPTS/JAVA_TOOL_OPTIONS：JVM参数（堆大小、GC、调试开关）
- 网关
  - SERVER_PORT=8080
  - SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR
  - SPRING_DATA_REDIS_HOST/PORT/PASSWORD
- 认证/用户/班级/神兽/任务/剧情/AI
  - SERVER_PORT
  - SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR
  - SPRING_DATASOURCE_URL/USERNAME/PASSWORD
  - SPRING_DATA_REDIS_HOST/PORT/PASSWORD
  - MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE
  - LOGGING_LEVEL_COM_CAMPUSBEAST

说明：上述键名与默认值来源于各服务application.yml中server、spring.cloud.nacos、spring.datasource、spring.data.redis、management、logging等节点。

章节来源
- [beast-gateway/src/main/resources/application.yml:1-22](file://beast-gateway/src/main/resources/application.yml#L1-L22)
- [beast-auth/src/main/resources/application.yml:1-24](file://beast-auth/src/main/resources/application.yml#L1-L24)
- [beast-user/src/main/resources/application.yml:1-22](file://beast-user/src/main/resources/application.yml#L1-L22)
- [beast-class/src/main/resources/application.yml:1-24](file://beast-class/src/main/resources/application.yml#L1-L24)
- [beast-pet/src/main/resources/application.yml:1-24](file://beast-pet/src/main/resources/application.yml#L1-L24)

### 数据卷挂载与持久化
- MySQL数据目录：/var/lib/mysql（由外部MySQL实例提供，容器内无需持久化）
- Redis数据目录：/data（如使用官方Redis镜像）
- 应用日志：/app/logs（可选，若启用文件日志）
- 配置文件：/app/config（可选，用于挂载外部yml覆盖默认配置）

注意：当前各服务application.yml中数据库与Redis地址均为localhost，生产环境需替换为宿主机或容器网络可达的地址。

章节来源
- [beast-auth/src/main/resources/application.yml:13-24](file://beast-auth/src/main/resources/application.yml#L13-L24)
- [beast-user/src/main/resources/application.yml:13-22](file://beast-user/src/main/resources/application.yml#L13-L22)
- [beast-class/src/main/resources/application.yml:13-24](file://beast-class/src/main/resources/application.yml#L13-L24)
- [beast-pet/src/main/resources/application.yml:13-24](file://beast-pet/src/main/resources/application.yml#L13-L24)

### 网络配置与服务发现
- 服务间通信：通过Nacos服务发现与LoadBalancer实现lb://服务名的路由。
- 网关路由：按Path前缀匹配并StripPrefix后转发至对应服务。
- 跨服务调用：部分服务引入OpenFeign，配合Sentinel做熔断降级。

章节来源
- [beast-gateway/src/main/resources/application.yml:23-77](file://beast-gateway/src/main/resources/application.yml#L23-L77)
- [beast-gateway/pom.xml:20-35](file://beast-gateway/pom.xml#L20-L35)
- [beast-auth/pom.xml:36-39](file://beast-auth/pom.xml#L36-L39)
- [beast-story/pom.xml:33-35](file://beast-story/pom.xml#L33-L35)

### 健康检查与探针
- Spring Boot Actuator暴露健康端点，默认include全部端点，health.show-details=always。
- 建议在编排层配置HTTP健康检查，指向/actuator/health；或使用Kubernetes的readiness/liveness探针。

章节来源
- [beast-auth/src/main/resources/application.yml:52-60](file://beast-auth/src/main/resources/application.yml#L52-L60)
- [beast-user/src/main/resources/application.yml:39-47](file://beast-user/src/main/resources/application.yml#L39-L47)
- [beast-class/src/main/resources/application.yml:40-48](file://beast-class/src/main/resources/application.yml#L40-L48)
- [beast-pet/src/main/resources/application.yml:40-48](file://beast-pet/src/main/resources/application.yml#L40-L48)

### 重启策略与弹性
- 推荐策略：on-failure:3、restart: unless-stopped，保证异常退出自动恢复。
- 资源限制：为每个服务设置CPU与内存上限，防止争用。
- 优雅停机：Spring Boot 3默认支持，可通过management.server.shutdown=graceful进一步调优。

章节来源
- [beast-auth/src/main/resources/application.yml:52-60](file://beast-auth/src/main/resources/application.yml#L52-L60)

### 镜像仓库管理与版本控制策略
- 命名规范：registry.example.com/campus-beast/<service>:<version>
- 标签策略：
  - 语义化版本：v1.2.3
  - Git提交短哈希：v1.2.3-abc1234
  - 分支/环境：dev、test、prod
- 推送流程：CI构建成功后推送镜像并记录制品元数据，关联发布单与变更清单。
- 安全扫描：在镜像入库前进行漏洞扫描，阻断高危风险。

[本节为通用实践说明，不直接分析具体文件]

## 依赖分析
下图展示各模块的Maven依赖关系，体现beast-common被多数服务复用，网关与认证、故事等模块额外引入Nacos、Sentinel、Redis、OpenFeign等组件。

```mermaid
graph LR
Root["campus-beast(pom)"] --> Common["beast-common"]
Root --> Gateway["beast-gateway"]
Root --> Auth["beast-auth"]
Root --> User["beast-user"]
Root --> ClassS["beast-class"]
Root --> Pet["beast-pet"]
Root --> Task["beast-task"]
Root --> Story["beast-story"]
Root --> AI["beast-ai"]
Gateway --> |依赖| Common
Auth --> |依赖| Common
User --> |依赖| Common
ClassS --> |依赖| Common
Pet --> |依赖| Common
Task --> |依赖| Common
Story --> |依赖| Common
AI --> |依赖| Common
```

图表来源
- [pom.xml:36-46](file://pom.xml#L36-L46)
- [beast-common/pom.xml:1-52](file://beast-common/pom.xml#L1-L52)
- [beast-gateway/pom.xml:1-61](file://beast-gateway/pom.xml#L1-L61)
- [beast-auth/pom.xml:1-79](file://beast-auth/pom.xml#L1-L79)
- [beast-user/pom.xml:1-66](file://beast-user/pom.xml#L1-L66)
- [beast-class/pom.xml:1-62](file://beast-class/pom.xml#L1-L62)
- [beast-pet/pom.xml:1-62](file://beast-pet/pom.xml#L1-L62)
- [beast-task/pom.xml:1-62](file://beast-task/pom.xml#L1-L62)
- [beast-story/pom.xml:1-66](file://beast-story/pom.xml#L1-L66)
- [beast-ai/pom.xml:1-54](file://beast-ai/pom.xml#L1-L54)

章节来源
- [pom.xml:36-46](file://pom.xml#L36-L46)

## 性能考虑
- JVM参数：根据容器可用内存设置-Xms/-Xmx，启用ZGC或G1GC，合理设置堆外内存与线程池。
- 连接池：Druid连接池大小与并发度需与数据库容量匹配。
- 缓存：Redis热点数据缓存，降低数据库压力。
- 限流与熔断：Sentinel规则按QPS/RT阈值配置，保护后端。
- 日志级别：生产环境降低日志级别，减少IO开销。

[本节为通用实践说明，不直接分析具体文件]

## 故障排查指南
- 服务无法注册到Nacos
  - 检查SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR与网络连通性
  - 确认namespace/group与配置一致
- 网关路由失败
  - 核对routes的id、uri、predicates与filters配置
  - 查看Sentinel控制台是否触发熔断
- 数据库/Redis连接失败
  - 校验SPRING_DATASOURCE_*与SPRING_DATA_REDIS_*环境变量
  - 确认端口、密码、时区与字符集
- 健康检查不通过
  - 访问/actuator/health查看详细状态
  - 检查依赖服务可用性

章节来源
- [beast-gateway/src/main/resources/application.yml:8-22](file://beast-gateway/src/main/resources/application.yml#L8-L22)
- [beast-auth/src/main/resources/application.yml:8-24](file://beast-auth/src/main/resources/application.yml#L8-L24)
- [beast-user/src/main/resources/application.yml:8-22](file://beast-user/src/main/resources/application.yml#L8-L22)
- [beast-class/src/main/resources/application.yml:8-24](file://beast-class/src/main/resources/application.yml#L8-L24)
- [beast-pet/src/main/resources/application.yml:8-24](file://beast-pet/src/main/resources/application.yml#L8-L24)

## 结论
通过统一的Dockerfile模板、多阶段构建与docker-compose编排，CampusBeast可实现快速、稳定、可观测的容器化部署。结合环境变量驱动、健康检查与重启策略，可在不同环境中保持一致的交付质量。建议在生产中引入镜像仓库、CI/CD流水线与监控告警体系，进一步提升可靠性与可维护性。

[本节为总结性内容，不直接分析具体文件]

## 附录

### docker-compose 编排建议（概念性说明）
- 服务分组
  - 基础设施：nacos、mysql、redis
  - 应用服务：gateway、auth、user、class、pet、task、story、ai
- 网络
  - 创建自定义bridge网络，使服务间通过服务名互通
- 环境变量
  - 使用.env文件或secrets注入敏感信息
- 数据卷
  - 为MySQL与Redis分配持久卷
- 健康检查
  - 为每个服务配置HTTP健康检查，依赖Nacos/Actuator
- 重启策略
  - 使用restart: unless-stopped或depends_on+条件启动

[本节为概念性说明，不直接分析具体文件]