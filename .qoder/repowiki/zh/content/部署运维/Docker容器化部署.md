# Docker容器化部署

<cite>
**本文引用的文件**
- [docker-compose.yml](file://docker-compose.yml)
- [beast-nacos/Dockerfile](file://beast-nacos/Dockerfile)
- [beast-gateway/Dockerfile](file://beast-gateway/Dockerfile)
- [beast-auth/Dockerfile](file://beast-auth/Dockerfile)
- [beast-user/Dockerfile](file://beast-user/Dockerfile)
- [beast-class/Dockerfile](file://beast-class/Dockerfile)
- [beast-pet/Dockerfile](file://beast-pet/Dockerfile)
- [beast-task/Dockerfile](file://beast-task/Dockerfile)
- [beast-story/Dockerfile](file://beast-story/Dockerfile)
- [beast-ai/Dockerfile](file://beast-ai/Dockerfile)
- [beast-shop/Dockerfile](file://beast-shop/Dockerfile)
- [beast-web/Dockerfile](file://beast-web/Dockerfile)
- [beast-nacos/src/main/resources/application.properties](file://beast-nacos/src/main/resources/application.properties)
- [beast-gateway/src/main/resources/bootstrap.yml](file://beast-gateway/src/main/resources/bootstrap.yml)
- [beast-auth/src/main/resources/bootstrap.yml](file://beast-auth/src/main/resources/bootstrap.yml)
</cite>

## 更新摘要
**所做更改**
- 新增完整的Docker Compose编排配置，包含所有微服务、基础设施和前端应用
- 新增Nacos服务注册与配置中心模块(beast-nacos)的完整实现
- 为所有后端服务提供优化的Dockerfile构建配置
- 新增前端Web应用的Dockerfile，使用多阶段构建优化镜像大小
- 完善健康检查、依赖管理和网络配置
- 添加MySQL 8.0、Redis 7、Nacos等基础设施服务的容器化配置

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
- 使用docker-compose统一编排所有服务，包括基础设施、微服务和前端应用
- 环境变量、数据卷挂载、网络等容器化最佳实践
- 镜像仓库管理与版本控制策略
- 健康检查与重启策略配置
- Nacos服务注册与配置中心的容器化部署

## 项目结构
CampusBeast采用Spring Cloud微服务架构，包含网关、认证、用户、班级、神兽、任务、剧情、AI、小卖部以及公共模块。各服务通过Nacos进行注册与配置，使用MySQL与Redis作为持久化与缓存支撑。前端采用Vue.js + Nginx静态资源部署。

```mermaid
graph TB
subgraph "基础设施层"
MySQL["MySQL 8.0<br/>端口: 3306"]
Redis["Redis 7<br/>端口: 6379"]
Nacos["Nacos Server<br/>端口: 8848, 9848"]
end
subgraph "微服务层"
GW["beast-gateway(8080)<br/>API网关"]
Auth["beast-auth(8081)<br/>认证服务"]
User["beast-user(8082)<br/>用户管理"]
ClassS["beast-class(8083)<br/>班级管理"]
Pet["beast-pet(8084)<br/>宠物系统"]
Task["beast-task(8085)<br/>任务调度"]
Story["beast-story(8086)<br/>故事服务"]
AI["beast-ai(8087)<br/>AI服务"]
Shop["beast-shop(8088)<br/>小卖部服务"]
end
subgraph "前端层"
UI["beast-ui(80)<br/>Vue.js + Nginx"]
end
Client["客户端/小程序"] --> UI
UI --> GW
GW --> Auth
GW --> User
GW --> ClassS
GW --> Pet
GW --> Task
GW --> Story
GW --> AI
GW --> Shop
Auth --> Nacos
User --> Nacos
ClassS --> Nacos
Pet --> Nacos
Task --> Nacos
Story --> Nacos
AI --> Nacos
Shop --> Nacos
Auth --> MySQL
User --> MySQL
ClassS --> MySQL
Pet --> MySQL
Task --> MySQL
Story --> MySQL
AI --> MySQL
Shop --> MySQL
Auth --> Redis
ClassS --> Redis
Pet --> Redis
Task --> Redis
Story --> Redis
Shop --> Redis
```

**图表来源**
- [docker-compose.yml:21-317](file://docker-compose.yml#L21-L317)

## 核心组件
- **基础设施服务**：MySQL 8.0数据库、Redis 7缓存、Nacos服务注册与配置中心
- **网关(beast-gateway)**：统一入口，路由到各业务服务，集成Sa-Token校验
- **认证(beast-auth)**：登录鉴权、令牌管理，依赖Redis与数据库
- **业务服务**：用户(beast-user)、班级(beast-class)、神兽(beast-pet)、任务(beast-task)、剧情(beast-story)、AI(beast-ai)、小卖部(beast-shop)
- **前端应用(beast-ui)**：Vue.js前端应用，通过Nginx静态资源部署
- **Nacos服务(beast-nacos)**：自定义Nacos服务器，支持MySQL持久化和认证功能

## 架构总览
下图展示从客户端到网关再到具体服务的请求路径，以及各服务间的依赖关系和健康检查机制。

```mermaid
sequenceDiagram
participant C as "客户端"
participant UI as "前端(beast-ui)"
participant G as "网关(beast-gateway)"
participant A as "认证服务(beast-auth)"
participant U as "用户服务(beast-user)"
participant N as "Nacos"
participant M as "MySQL"
participant R as "Redis"
C->>UI : "访问 http : //localhost"
UI->>G : "HTTP /api/** 请求"
G->>N : "服务发现"
G->>A : "转发认证请求"
A->>R : "读写Token/会话"
A->>M : "读取用户信息"
A-->>G : "返回鉴权结果"
G->>U : "转发业务请求"
U->>M : "数据库操作"
U-->>G : "返回业务数据"
G-->>UI : "响应数据"
UI-->>C : "页面渲染"
```

**图表来源**
- [docker-compose.yml:94-114](file://docker-compose.yml#L94-L114)
- [docker-compose.yml:115-135](file://docker-compose.yml#L115-L135)
- [docker-compose.yml:136-159](file://docker-compose.yml#L136-L159)

## 详细组件分析

### 基础设施服务配置

#### MySQL 8.0数据库服务
- **镜像**：mysql:8.0
- **端口**：3306
- **数据持久化**：使用命名卷mysql-data
- **初始化脚本**：自动执行sql/init.sql
- **字符集**：utf8mb4_unicode_ci
- **健康检查**：mysqladmin ping命令

#### Redis 7缓存服务
- **镜像**：redis:7-alpine
- **端口**：6379
- **密码保护**：redis123
- **数据持久化**：启用AOF模式
- **健康检查**：redis-cli ping命令

#### Nacos服务注册中心
- **自定义镜像**：基于java:21-anolis构建
- **端口**：8848(HTTP), 9848(客户端通信)
- **认证配置**：启用身份验证和令牌机制
- **数据库持久化**：连接MySQL存储配置数据
- **启动延迟**：等待30秒确保依赖服务就绪

**章节来源**
- [docker-compose.yml:25-48](file://docker-compose.yml#L25-L48)
- [docker-compose.yml:49-65](file://docker-compose.yml#L49-L65)
- [docker-compose.yml:66-93](file://docker-compose.yml#L66-L93)
- [beast-nacos/Dockerfile:1-20](file://beast-nacos/Dockerfile#L1-L20)
- [beast-nacos/src/main/resources/application.properties:17-92](file://beast-nacos/src/main/resources/application.properties#L17-L92)

### 微服务Dockerfile配置

#### 统一的Java服务构建模板
所有后端服务采用统一的Dockerfile模板，具有以下特点：
- **基础镜像**：registry.cn-hangzhou.aliyuncs.com/dockerhub_mirror/java:21-anolis
- **时区设置**：Asia/Shanghai
- **JVM参数**：根据服务类型调整内存配置
- **安全优化**：使用/dev/./urandom加速随机数生成
- **启动延迟**：sleep 30秒确保依赖服务就绪

#### 各服务端口分配
- beast-gateway: 8080
- beast-auth: 8081
- beast-user: 8082
- beast-class: 8083
- beast-pet: 8084
- beast-task: 8085
- beast-story: 8086
- beast-ai: 8087
- beast-shop: 8088

**章节来源**
- [beast-gateway/Dockerfile:1-20](file://beast-gateway/Dockerfile#L1-L20)
- [beast-auth/Dockerfile:1-20](file://beast-auth/Dockerfile#L1-L20)
- [beast-user/Dockerfile:1-20](file://beast-user/Dockerfile#L1-L20)
- [beast-class/Dockerfile:1-20](file://beast-class/Dockerfile#L1-L20)
- [beast-pet/Dockerfile:1-20](file://beast-pet/Dockerfile#L1-L20)
- [beast-task/Dockerfile:1-20](file://beast-task/Dockerfile#L1-L20)
- [beast-story/Dockerfile:1-20](file://beast-story/Dockerfile#L1-L20)
- [beast-ai/Dockerfile:1-20](file://beast-ai/Dockerfile#L1-L20)
- [beast-shop/Dockerfile:1-20](file://beast-shop/Dockerfile#L1-L20)

### 前端应用Dockerfile配置

#### 多阶段构建优化
前端应用采用双阶段构建策略：
- **构建阶段**：使用node:20-alpine镜像，安装依赖并构建Vue.js应用
- **运行阶段**：使用nginx:alpine镜像，仅包含静态资源和Nginx配置
- **镜像优化**：最终镜像仅包含必要的运行时文件，显著减小体积

#### Nginx配置
- **静态资源**：serve构建后的dist目录
- **时区设置**：Asia/Shanghai
- **端口映射**：80端口对外暴露

**章节来源**
- [beast-web/Dockerfile:1-30](file://beast-web/Dockerfile#L1-L30)

### Docker Compose编排配置

#### 网络配置
- **自定义网络**：beast-net (bridge驱动)
- **服务隔离**：所有服务在同一网络中互通
- **端口映射**：仅对外暴露必要端口

#### 数据卷管理
- **mysql-data**: MySQL数据持久化
- **redis-data**: Redis数据持久化
- **初始化脚本**: ./sql/init.sql挂载到容器

#### 服务依赖管理
- **健康检查依赖**：Nacos依赖MySQL健康状态
- **启动顺序**：基础设施 → 注册中心 → 业务服务 → 前端
- **重启策略**：unless-stopped保证服务自动恢复

#### 环境变量配置
所有服务通过环境变量注入配置：
- **Nacos地址**：SPRING_CLOUD_NACOS_CONFIG_SERVER_ADDR/SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR
- **数据库连接**：SPRING_DATASOURCE_URL/SPRING_DATASOURCE_PASSWORD
- **Redis连接**：SPRING_DATA_REDIS_HOST/SPRING_DATA_REDIS_PASSWORD
- **JVM参数**：JAVA_OPTS

**章节来源**
- [docker-compose.yml:13-20](file://docker-compose.yml#L13-L20)
- [docker-compose.yml:94-317](file://docker-compose.yml#L94-L317)

### 服务发现与配置管理

#### Nacos配置
- **命名空间**：campus-beast
- **分组**：DEFAULT_GROUP
- **配置文件格式**：yml
- **认证机制**：启用身份验证和令牌

#### 服务间通信
- **服务发现**：通过Nacos实现动态服务发现
- **负载均衡**：Spring Cloud LoadBalancer
- **熔断降级**：Sentinel集成（在网关层）

**章节来源**
- [beast-gateway/src/main/resources/bootstrap.yml:1-10](file://beast-gateway/src/main/resources/bootstrap.yml#L1-L10)
- [beast-auth/src/main/resources/bootstrap.yml:1-10](file://beast-auth/src/main/resources/bootstrap.yml#L1-L10)
- [beast-nacos/src/main/resources/application.properties:33-92](file://beast-nacos/src/main/resources/application.properties#L33-L92)

### 健康检查与监控

#### 基础设施健康检查
- **MySQL**：mysqladmin ping命令
- **Redis**：redis-cli -a password ping命令
- **Nacos**：HTTP健康端点

#### 应用健康检查
- **Actuator端点**：/actuator/health
- **依赖检查**：数据库连接、Redis连接、Nacos注册状态
- **自定义探针**：可根据业务需求扩展

**章节来源**
- [docker-compose.yml:43-47](file://docker-compose.yml#L43-L47)
- [docker-compose.yml:60-64](file://docker-compose.yml#L60-L64)

### 安全配置

#### 认证与授权
- **Nacos认证**：启用身份验证，配置密钥和令牌
- **Redis密码**：requirepass redis123
- **数据库密码**：root123（生产环境应修改）

#### 网络安全
- **端口限制**：仅暴露必要的外部端口
- **网络隔离**：自定义bridge网络
- **访问控制**：Nacos白名单URL配置

**章节来源**
- [docker-compose.yml:73-84](file://docker-compose.yml#L73-L84)
- [docker-compose.yml:57](file://docker-compose.yml#L57)
- [beast-nacos/src/main/resources/application.properties:68-91](file://beast-nacos/src/main/resources/application.properties#L68-L91)

## 依赖分析
下图展示Docker Compose中的服务依赖关系，体现基础设施依赖、服务间依赖和启动顺序。

```mermaid
graph TD
subgraph "基础设施"
MySQL["MySQL 8.0"]
Redis["Redis 7"]
end
subgraph "注册中心"
Nacos["Nacos Server"]
end
subgraph "应用服务"
Gateway["beast-gateway"]
Auth["beast-auth"]
User["beast-user"]
ClassS["beast-class"]
Pet["beast-pet"]
Task["beast-task"]
Story["beast-story"]
AI["beast-ai"]
Shop["beast-shop"]
end
subgraph "前端"
UI["beast-ui"]
end
MySQL --> Nacos
Nacos --> Gateway
Nacos --> Auth
Nacos --> User
Nacos --> ClassS
Nacos --> Pet
Nacos --> Task
Nacos --> Story
Nacos --> AI
Nacos --> Shop
Redis --> Auth
Redis --> ClassS
Redis --> Pet
Redis --> Task
Redis --> Story
Redis --> Shop
Gateway --> Auth
Gateway --> User
Gateway --> ClassS
Gateway --> Pet
Gateway --> Task
Gateway --> Story
Gateway --> AI
Gateway --> Shop
UI --> Gateway
```

**图表来源**
- [docker-compose.yml:21-317](file://docker-compose.yml#L21-L317)

## 性能考虑

### JVM参数优化
- **堆内存设置**：根据服务负载调整-Xms/-Xmx参数
- **垃圾回收**：使用G1GC或ZGC提升性能
- **线程池配置**：根据并发需求调整线程池大小

### 数据库连接池
- **连接数配置**：根据数据库容量和业务量调整
- **超时设置**：合理配置连接超时和查询超时
- **连接复用**：启用连接池以提高性能

### 缓存策略
- **热点数据**：Redis缓存常用查询结果
- **缓存过期**：设置合理的TTL避免内存泄漏
- **缓存穿透**：实现布隆过滤器防止恶意查询

### 网络优化
- **连接复用**：HTTP/2和连接池优化
- **负载均衡**：合理分配请求到多个实例
- **CDN加速**：静态资源使用CDN分发

## 故障排查指南

### 服务启动失败
- **检查日志**：查看容器日志输出
- **依赖服务**：确认MySQL、Redis、Nacos是否正常运行
- **端口冲突**：检查端口是否被占用
- **内存不足**：调整JVM参数或增加容器内存限制

### 服务无法注册到Nacos
- **网络连接**：确认Nacos服务地址可达
- **认证配置**：检查用户名密码和令牌配置
- **命名空间**：确认namespace和group配置正确
- **防火墙**：检查8848和9848端口是否开放

### 数据库连接问题
- **连接字符串**：检查URL、用户名、密码配置
- **网络连通性**：确认数据库服务可访问
- **权限配置**：检查数据库用户权限
- **字符集**：确认字符集和排序规则配置

### Redis连接问题
- **密码配置**：检查REDIS_PASSWORD环境变量
- **网络配置**：确认Redis服务地址和端口
- **内存限制**：检查Redis内存使用情况
- **持久化**：确认AOF/RDB配置正常

### 前端访问问题
- **构建产物**：检查dist目录是否正确构建
- **Nginx配置**：确认反向代理配置正确
- **跨域问题**：检查CORS配置
- **静态资源**：确认静态文件路径正确

## 结论
通过完整的Docker容器化方案和docker-compose编排，CampusBeast实现了快速、稳定、可观测的微服务部署。统一的Dockerfile模板、完善的健康检查机制、合理的依赖管理和安全配置，确保了系统在不同环境下的稳定运行。建议在生产环境中进一步完善监控告警、日志收集和安全加固措施。

## 附录

### 快速部署指南

#### 前置要求
- Docker Engine 20.10+
- Docker Compose v2+
- Maven 3.6+（用于构建后端服务）
- Node.js 20+（用于构建前端）

#### 一键部署步骤
```bash
# 1. 构建所有后端服务
mvn clean package -DskipTests

# 2. 构建前端应用
cd beast-web
npm install
npm run build
cd ..

# 3. 启动所有服务
docker-compose up -d

# 4. 查看服务状态
docker-compose ps

# 5. 查看服务日志
docker-compose logs -f
```

#### 服务访问地址
- **前端应用**：http://localhost
- **Nacos控制台**：http://localhost:8848/nacos
- **默认账号**：nacos/nacos

#### 停止和清理
```bash
# 停止所有服务
docker-compose down

# 停止并删除数据卷
docker-compose down -v

# 删除所有镜像
docker rmi $(docker images -q campus-beast*)
```

### 环境变量参考

#### 通用配置
| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| SPRING_PROFILES_ACTIVE | Spring环境标识 | dev |
| JAVA_OPTS | JVM参数 | -Xms256m -Xmx512m |
| TZ | 时区设置 | Asia/Shanghai |

#### 数据库配置
| 变量名 | 说明 | 示例 |
|--------|------|------|
| SPRING_DATASOURCE_URL | 数据库连接URL | jdbc:mysql://mysql:3306/campus_beast |
| SPRING_DATASOURCE_USERNAME | 数据库用户名 | root |
| SPRING_DATASOURCE_PASSWORD | 数据库密码 | root123 |

#### Redis配置
| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| SPRING_DATA_REDIS_HOST | Redis主机 | redis |
| SPRING_DATA_REDIS_PORT | Redis端口 | 6379 |
| SPRING_DATA_REDIS_PASSWORD | Redis密码 | redis123 |

#### Nacos配置
| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| SPRING_CLOUD_NACOS_CONFIG_SERVER_ADDR | Nacos配置中心地址 | beast-nacos:8848 |
| SPRING_CLOUD_NACOS_DISCOVERY_SERVER_ADDR | Nacos注册中心地址 | beast-nacos:8848 |

### 数据备份与恢复

#### MySQL备份
```bash
# 备份数据库
docker exec beast-mysql mysqldump -u root -proot123 campus_beast > backup.sql

# 恢复数据库
docker exec -i beast-mysql mysql -u root -proot123 campus_beast < backup.sql
```

#### Redis备份
```bash
# 复制数据文件
docker cp beast-redis:/data/dump.rdb ./redis-backup.rdb

# 恢复数据
docker cp ./redis-backup.rdb beast-redis:/data/dump.rdb
```

### 监控与日志

#### 查看服务状态
```bash
# 查看所有服务状态
docker-compose ps

# 查看特定服务日志
docker-compose logs beast-gateway

# 实时跟踪日志
docker-compose logs -f beast-auth
```

#### 健康检查端点
- **Actuator健康检查**：http://localhost:8080/actuator/health
- **Nacos健康检查**：http://localhost:8848/nacos/v1/ns/operator/server/stats