# Kubernetes集群部署

<cite>
**本文引用的文件**   
- [README.md](file://README.md)
- [beast-gateway/application.yml](file://beast-gateway/src/main/resources/application.yml)
- [beast-auth/application.yml](file://beast-auth/src/main/resources/application.yml)
- [beast-user/application.yml](file://beast-user/src/main/resources/application.yml)
- [beast-class/application.yml](file://beast-class/src/main/resources/application.yml)
- [beast-pet/application.yml](file://beast-pet/src/main/resources/application.yml)
- [beast-task/application.yml](file://beast-task/src/main/resources/application.yml)
- [beast-story/application.yml](file://beast-story/src/main/resources/application.yml)
- [beast-ai/application.yml](file://beast-ai/src/main/resources/application.yml)
- [beast-gateway/bootstrap.yml](file://beast-gateway/src/main/resources/bootstrap.yml)
- [beast-auth/bootstrap.yml](file://beast-auth/src/main/resources/bootstrap.yml)
- [beast-user/bootstrap.yml](file://beast-user/src/main/resources/bootstrap.yml)
- [beast-class/bootstrap.yml](file://beast-class/src/main/resources/bootstrap.yml)
- [beast-pet/bootstrap.yml](file://beast-pet/src/main/resources/bootstrap.yml)
- [beast-task/bootstrap.yml](file://beast-task/src/main/resources/bootstrap.yml)
- [beast-story/bootstrap.yml](file://beast-story/src/main/resources/bootstrap.yml)
- [beast-ai/bootstrap.yml](file://beast-ai/src/main/resources/bootstrap.yml)
- [beast-ai/AiConfig.java](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与高可用](#性能与高可用)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：Kubernetes资源清单与Helm模板](#附录kubernetes资源清单与helm模板)

## 简介
本文件面向CampusBeast微服务系统，提供在Kubernetes集群中的完整部署方案。内容覆盖Deployment、Service、ConfigMap、Secret等基础资源定义；服务发现与负载均衡策略；Ingress控制器与域名路由；持久化存储与备份策略；滚动更新、蓝绿与灰度发布；以及监控指标采集与告警规则配置。文档同时结合仓库中各服务的application.yml与bootstrap.yml配置，给出可落地的部署建议与最佳实践。

## 项目结构
CampusBeast采用Spring Cloud微服务架构，包含网关、认证、用户、班级、神兽、任务、剧情、AI等多个独立服务，统一通过Nacos进行服务注册与配置管理，并通过Spring Cloud Gateway对外暴露REST API。

```mermaid
graph TB
subgraph "外部"
Client["客户端"]
Ingress["Ingress 控制器"]
end
subgraph "Kubernetes 集群"
GW["beast-gateway<br/>端口: 8080"]
Auth["beast-auth<br/>端口: 8081"]
User["beast-user<br/>端口: 8082"]
ClassSrv["beast-class<br/>端口: 8083"]
Pet["beast-pet<br/>端口: 8084"]
Task["beast-task<br/>端口: 8085"]
Story["beast-story<br/>端口: 8086"]
AI["beast-ai<br/>端口: 8087"]
Nacos["Nacos 注册/配置中心"]
DB["MySQL"]
Redis["Redis"]
end
Client --> Ingress --> GW
GW --> Auth
GW --> User
GW --> ClassSrv
GW --> Pet
GW --> Task
GW --> Story
GW --> AI
Auth --> DB
User --> DB
ClassSrv --> DB
Pet --> DB
Task --> DB
Story --> DB
Auth --> Redis
ClassSrv --> Redis
Pet --> Redis
Task --> Redis
Story --> Redis
GW -.-> Nacos
Auth -.-> Nacos
User -.-> Nacos
ClassSrv -.-> Nacos
Pet -.-> Nacos
Task -.-> Nacos
Story -.-> Nacos
AI -.-> Nacos
```

图表来源
- [beast-gateway/application.yml:1-99](file://beast-gateway/src/main/resources/application.yml#L1-L99)
- [beast-auth/application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)
- [beast-user/application.yml:1-50](file://beast-user/src/main/resources/application.yml#L1-L50)
- [beast-class/application.yml:1-51](file://beast-class/src/main/resources/application.yml#L1-L51)
- [beast-pet/application.yml:1-51](file://beast-pet/src/main/resources/application.yml#L1-L51)
- [beast-task/application.yml:1-51](file://beast-task/src/main/resources/application.yml#L1-L51)
- [beast-story/application.yml:1-58](file://beast-story/src/main/resources/application.yml#L1-L58)
- [beast-ai/application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)

章节来源
- [README.md:1-77](file://README.md#L1-L77)

## 核心组件
- 网关（beast-gateway）
  - 负责统一入口、路由转发、前缀剥离、熔断降级（Sentinel）。
  - 使用lb://服务名进行后端服务发现与负载均衡。
- 业务服务（auth/user/class/pet/task/story/ai）
  - 各自监听不同端口，连接MySQL与可选的Redis缓存。
  - 通过Nacos完成服务注册与配置拉取。
- 配置中心（Nacos）
  - 所有服务通过bootstrap.yml指定server-addr、namespace、group与file-extension。
- 外部依赖
  - MySQL：所有业务服务均配置JDBC连接信息。
  - Redis：部分服务启用缓存与分布式锁能力。
  - Sentinel：用于限流、熔断与降级。

章节来源
- [beast-gateway/application.yml:1-99](file://beast-gateway/src/main/resources/application.yml#L1-L99)
- [beast-auth/application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)
- [beast-user/application.yml:1-50](file://beast-user/src/main/resources/application.yml#L1-L50)
- [beast-class/application.yml:1-51](file://beast-class/src/main/resources/application.yml#L1-L51)
- [beast-pet/application.yml:1-51](file://beast-pet/src/main/resources/application.yml#L1-L51)
- [beast-task/application.yml:1-51](file://beast-task/src/main/resources/application.yml#L1-L51)
- [beast-story/application.yml:1-58](file://beast-story/src/main/resources/application.yml#L1-L58)
- [beast-ai/application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)
- [beast-gateway/bootstrap.yml:1-10](file://beast-gateway/src/main/resources/bootstrap.yml#L1-L10)
- [beast-auth/bootstrap.yml:1-10](file://beast-auth/src/main/resources/bootstrap.yml#L1-L10)
- [beast-user/bootstrap.yml:1-10](file://beast-user/src/main/resources/bootstrap.yml#L1-L10)
- [beast-class/bootstrap.yml:1-10](file://beast-class/src/main/resources/bootstrap.yml#L1-L10)
- [beast-pet/bootstrap.yml:1-10](file://beast-pet/src/main/resources/bootstrap.yml#L1-L10)
- [beast-task/bootstrap.yml:1-10](file://beast-task/src/main/resources/bootstrap.yml#L1-L10)
- [beast-story/bootstrap.yml:1-10](file://beast-story/src/main/resources/bootstrap.yml#L1-L10)
- [beast-ai/bootstrap.yml:1-10](file://beast-ai/src/main/resources/bootstrap.yml#L1-L10)

## 架构总览
从Kubernetes视角，整体由以下层次构成：
- 接入层：Ingress + Service（NodePort/LoadBalancer）将外部流量引入集群。
- 网关层：beast-gateway作为统一API网关，基于路径匹配路由到具体微服务。
- 业务层：各微服务以Deployment多副本运行，通过Service聚合Pod，实现水平扩展与负载均衡。
- 数据层：MySQL与Redis作为有状态依赖，建议使用StatefulSet或托管数据库/缓存。
- 治理层：Nacos提供服务注册与动态配置；Sentinel提供限流熔断。

```mermaid
sequenceDiagram
participant C as "客户端"
participant I as "Ingress"
participant S as "Gateway Service"
participant G as "beast-gateway Pod"
participant B as "后端服务(如beast-auth)"
participant D as "MySQL/Redis/Nacos"
C->>I : HTTPS /api/auth/**
I->>S : 转发到ClusterIP
S->>G : 负载均衡到某个gateway Pod
G->>B : lb : //beast-auth 调用
B->>D : 访问数据库/缓存/配置中心
D-->>B : 返回结果
B-->>G : 响应
G-->>C : 最终响应
```

图表来源
- [beast-gateway/application.yml:23-77](file://beast-gateway/src/main/resources/application.yml#L23-L77)

## 详细组件分析

### 网关与服务发现
- 路由规则
  - /api/auth/** → beast-auth
  - /api/user/** → beast-user
  - /api/class/**,/api/student/**,/api/school/** → beast-class
  - /api/pet/** → beast-pet
  - /api/task/** → beast-task
  - /api/story/** → beast-story
  - /api/ai/** → beast-ai
- 过滤器
  - StripPrefix=1：去除/api前缀后转发至下游服务。
  - Sentinel：对关键路由启用熔断降级，fallbackUri指向本地处理端点。
- 服务发现
  - 使用lb://服务名方式，依赖Nacos注册的服务列表进行负载均衡。

```mermaid
flowchart TD
Start(["请求进入网关"]) --> Match["匹配路径规则"]
Match --> |命中| Strip["StripPrefix=1"]
Match --> |未命中| Reject["拒绝/默认路由"]
Strip --> LB["选择后端实例(lb://服务名)"]
LB --> Sentinel{"是否开启Sentinel?"}
Sentinel --> |是| Fallback["触发降级逻辑"]
Sentinel --> |否| Forward["转发到后端服务"]
Fallback --> End(["返回降级响应"])
Forward --> End
Reject --> End
```

图表来源
- [beast-gateway/application.yml:23-77](file://beast-gateway/src/main/resources/application.yml#L23-L77)

章节来源
- [beast-gateway/application.yml:1-99](file://beast-gateway/src/main/resources/application.yml#L1-L99)

### 认证服务（beast-auth）
- 功能要点
  - 基于Sa-Token进行鉴权，Token名称、风格、并发与会话策略在配置中声明。
  - 连接MySQL与Redis，支持逻辑删除字段配置。
  - 暴露Actuator健康检查端点。
- 部署建议
  - 将数据库与Redis凭据放入Secret。
  - 使用ConfigMap挂载非敏感配置（如MyBatis Plus全局配置）。
  - 设置合理的探针与资源限制，确保快速扩缩容与健康自愈。

章节来源
- [beast-auth/application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)

### 用户服务（beast-user）
- 功能要点
  - 连接MySQL，启用MyBatis Plus逻辑删除。
  - 暴露健康检查端点。
- 部署建议
  - 与认证服务类似，使用Secret管理数据库凭据。
  - 若后续引入Redis，需同步配置并挂载Secret。

章节来源
- [beast-user/application.yml:1-50](file://beast-user/src/main/resources/application.yml#L1-L50)

### 班级服务（beast-class）
- 功能要点
  - 连接MySQL与Redis，启用MyBatis Plus逻辑删除。
  - 暴露健康检查端点。
- 部署建议
  - 为Redis连接配置Secret。
  - 合理设置连接池参数与缓存过期策略。

章节来源
- [beast-class/application.yml:1-51](file://beast-class/src/main/resources/application.yml#L1-L51)

### 神兽服务（beast-pet）
- 功能要点
  - 连接MySQL与Redis，启用MyBatis Plus逻辑删除。
  - 暴露健康检查端点。
- 部署建议
  - 关注读写分离与热点Key优化。

章节来源
- [beast-pet/application.yml:1-51](file://beast-pet/src/main/resources/application.yml#L1-L51)

### 任务服务（beast-task）
- 功能要点
  - 连接MySQL与Redis，启用MyBatis Plus逻辑删除。
  - 暴露健康检查端点。
- 部署建议
  - 针对定时任务场景，建议增加CPU/内存限制与优雅停机。

章节来源
- [beast-task/application.yml:1-51](file://beast-task/src/main/resources/application.yml#L1-L51)

### 剧情服务（beast-story）
- 功能要点
  - 连接MySQL与Redis，启用MyBatis Plus逻辑删除。
  - 暴露健康检查端点。
  - 包含AI相关配置项（apiKey、apiUrl、model等），应通过Secret注入。
- 部署建议
  - AI密钥必须通过Secret注入，避免明文出现在镜像或ConfigMap中。

章节来源
- [beast-story/application.yml:1-58](file://beast-story/src/main/resources/application.yml#L1-L58)

### AI服务（beast-ai）
- 功能要点
  - 提供AI能力，读取ai.*配置项。
  - AiConfig类绑定ai前缀的配置属性。
- 部署建议
  - 将AI密钥与URL等敏感信息放入Secret。
  - 根据模型调用延迟与吞吐调整副本数与资源配额。

章节来源
- [beast-ai/application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)
- [beast-ai/AiConfig.java:1-22](file://beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java#L1-L22)

## 依赖关系分析
- 服务间通信
  - 网关通过lb://服务名调用下游服务，依赖Nacos服务发现。
- 外部依赖
  - MySQL：所有业务服务均配置JDBC连接。
  - Redis：部分服务启用缓存。
  - Nacos：所有服务通过bootstrap.yml连接配置中心。
  - Sentinel：各服务均配置dashboard与端口。

```mermaid
graph LR
GW["beast-gateway"] --> AUTH["beast-auth"]
GW --> USER["beast-user"]
GW --> CLASS["beast-class"]
GW --> PET["beast-pet"]
GW --> TASK["beast-task"]
GW --> STORY["beast-story"]
GW --> AI["beast-ai"]
AUTH --> DB["MySQL"]
USER --> DB
CLASS --> DB
PET --> DB
TASK --> DB
STORY --> DB
AUTH --> REDIS["Redis"]
CLASS --> REDIS
PET --> REDIS
TASK --> REDIS
STORY --> REDIS
GW -.-> NACOS["Nacos"]
AUTH -.-> NACOS
USER -.-> NACOS
CLASS -.-> NACOS
PET -.-> NACOS
TASK -.-> NACOS
STORY -.-> NACOS
AI -.-> NACOS
```

图表来源
- [beast-gateway/application.yml:1-99](file://beast-gateway/src/main/resources/application.yml#L1-L99)
- [beast-auth/application.yml:1-63](file://beast-auth/src/main/resources/application.yml#L1-L63)
- [beast-user/application.yml:1-50](file://beast-user/src/main/resources/application.yml#L1-L50)
- [beast-class/application.yml:1-51](file://beast-class/src/main/resources/application.yml#L1-L51)
- [beast-pet/application.yml:1-51](file://beast-pet/src/main/resources/application.yml#L1-L51)
- [beast-task/application.yml:1-51](file://beast-task/src/main/resources/application.yml#L1-L51)
- [beast-story/application.yml:1-58](file://beast-story/src/main/resources/application.yml#L1-L58)
- [beast-ai/application.yml:1-38](file://beast-ai/src/main/resources/application.yml#L1-L38)

## 性能与高可用
- 水平扩展
  - 为每个服务设置合理的minReplicas与maxReplicas，结合HPA基于CPU/内存或自定义指标自动扩缩容。
- 负载均衡
  - 网关侧使用Spring Cloud LoadBalancer；K8s Service层面也具备四层负载均衡能力。
- 健康检查
  - 利用Actuator暴露健康端点，配置liveness/readiness探针，保障滚动更新与故障自愈。
- 限流熔断
  - 通过Sentinel对关键路由或服务进行限流与降级，提升系统韧性。
- 配置与密钥
  - 使用ConfigMap管理非敏感配置，Secret管理数据库、Redis、AI密钥等敏感信息。
- 网络与域名
  - 通过Ingress暴露HTTPS域名，配合TLS证书与HTTP重定向策略。

[本节为通用指导，不直接分析具体文件]

## 故障排查指南
- 网关路由问题
  - 检查路径匹配与StripPrefix是否正确。
  - 确认Nacos中下游服务已注册且健康。
- 鉴权失败
  - 核对Sa-Token配置与Header传递策略。
- 数据库连接异常
  - 校验Secret中用户名/密码与网络连通性。
- Redis连接异常
  - 校验地址、端口、密码及防火墙策略。
- Sentinel控制台不可达
  - 检查dashboard地址与各服务sentinel.transport.port。
- 健康检查失败
  - 查看Actuator端点与探针配置，确认应用启动顺序与依赖就绪。

章节来源
- [beast-gateway/application.yml:79-99](file://beast-gateway/src/main/resources/application.yml#L79-L99)
- [beast-auth/application.yml:52-63](file://beast-auth/src/main/resources/application.yml#L52-L63)
- [beast-user/application.yml:39-50](file://beast-user/src/main/resources/application.yml#L39-L50)
- [beast-class/application.yml:40-51](file://beast-class/src/main/resources/application.yml#L40-L51)
- [beast-pet/application.yml:40-51](file://beast-pet/src/main/resources/application.yml#L40-L51)
- [beast-task/application.yml:40-51](file://beast-task/src/main/resources/application.yml#L40-L51)
- [beast-story/application.yml:47-58](file://beast-story/src/main/resources/application.yml#L47-L58)
- [beast-ai/application.yml:27-38](file://beast-ai/src/main/resources/application.yml#L27-L38)

## 结论
本方案围绕CampusBeast的微服务特性，给出了在Kubernetes上的端到端部署思路：以Ingress为入口，Gateway做统一路由与治理，业务服务无状态化部署，外部依赖通过Secret与ConfigMap注入，结合Nacos与Sentinel实现弹性与韧性。在生产环境建议进一步引入Prometheus+Grafana监控、ELK日志体系、持久卷与备份策略，并完善CI/CD流水线以实现自动化发布与回滚。

[本节为总结性内容，不直接分析具体文件]

## 附录：Kubernetes资源清单与Helm模板

说明
- 以下为可直接使用的资源清单与Helm模板示例，便于快速落地。请根据实际环境替换命名空间、镜像、Secret与资源配置。

### 命名空间与公共配置
- 命名空间：campus-beast
- ConfigMap：存放非敏感配置（如MyBatis Plus开关、日志级别等）
- Secret：存放数据库、Redis、AI密钥等敏感信息

### 数据库与缓存
- MySQL：建议使用托管数据库或StatefulSet+PVC，开启主从与备份。
- Redis：建议使用托管缓存或StatefulSet+PVC，开启持久化与快照。

### 服务发现与配置中心
- Nacos：建议以StatefulSet部署，至少2副本，持久化元数据。

### 网关与业务服务
- Deployment：每个服务一个Deployment，副本数按负载设定。
- Service：每个服务一个ClusterIP Service，供内部调用。
- Ingress：统一域名与路径映射，开启TLS。

### 滚动更新与回滚
- 使用RollingUpdate策略，设置maxUnavailable与maxSurge。
- 配置readinessProbe，确保新Pod就绪后再切流。

### 蓝绿与灰度发布
- 蓝绿：通过Service切换选择器标签实现全量切换。
- 灰度：借助Ingress权重或Istio TrafficSplit实现按比例分流。

### 监控与告警
- Prometheus：抓取Spring Boot Actuator与JVM指标。
- Grafana：可视化展示关键指标。
- Alertmanager：配置阈值告警（错误率、延迟、资源使用率等）。

### Helm Chart结构建议
- templates/deployment.yaml
- templates/service.yaml
- templates/configmap.yaml
- templates/secret.yaml
- templates/ingress.yaml
- values.yaml：集中管理镜像、副本数、资源限制、域名、TLS等

### 资源清单示例（节选）
- 命名空间
  - 创建命名空间：campus-beast
- Secret
  - 包含数据库、Redis、AI密钥等键值
- ConfigMap
  - 包含非敏感配置项
- Deployment（以beast-auth为例）
  - 镜像、副本数、探针、环境变量（引用Secret/ConfigMap）、资源限制
- Service（以beast-auth为例）
  - ClusterIP类型，端口映射
- Ingress
  - 域名、路径、TLS证书、注解（如限流、重写等）

[本节为模板与示例指引，不直接分析具体文件]