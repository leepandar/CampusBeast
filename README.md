# CampusBeast

一个 AI 驱动的班级电子宠物平台，通过神兽进化、班级协作和 AI 剧情，让学习游戏化。

《数码宝贝》是90后童年的回忆，亚古兽进化。。。所以我想把数码宝贝的进化史结合进校园宠物。功能正在开发中，敬请期待。

|  ![亚古兽](docs/shumabaobei1.png)  | 
|:-----| 
|  | 

🚀 AI Native → AI 原生

🐉 Classroom Virtual Beast → 课堂虚拟灵兽

🎮 Gamified Education → 游戏化教育

🤖 LLM Powered → 大语言模型驱动

📱 Mini Program Ready → 支持小程序

☁️ Cloud Native → 云原生

🔓 Open Source → 开源

---

## 📚 项目文档

| 文档名称     | 描述 |
|:---------| :--- |
| [产品需求文档](docs/01-产品需求.md) | 产品概述、核心玩法、功能设计 |
| [系统架构设计](docs/02-系统架构设计.md) | 技术选型、模块设计、部署架构 |
| [数据库设计](docs/03-数据库设计.md)  | 表结构、ER关系、索引设计 |

---

## 🛠️ 技术栈

| 组件 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 3.3.0 | 基础开发框架 |
| Spring Cloud | 2023.0.2 | 微服务治理 |
| Spring Cloud Alibaba | 2023.0.1.0 | 阿里微服务组件 |
| Nacos | 2.4+ | 服务注册与配置中心 |
| Spring Cloud Gateway | - | API网关 |
| OpenFeign | - | 服务间通信 |
| Spring Cloud LoadBalancer | - | 负载均衡 |
| Sentinel | 1.8+ | 熔断降级限流 |
| Seata | 2.0.0 | 分布式事务 |
| SkyWalking | 9.7.0 | 链路追踪 |
| MyBatis Plus | 3.5.5 | ORM框架 |
| Sa-Token | 1.37.0 | 权限认证 |
| MySQL | 8.x | 关系型数据库 |
| Redis | 7.x | 缓存与分布式锁 |
| Druid | 1.2.20 | 数据库连接池 |
| Redisson | 3.26.1 | Redis客户端 |
| Prometheus + Grafana | - | 指标监控 |
| ELK / Loki | - | 日志聚合 |
| ShardingSphere | - | 分库分表 |

---

## 📁 项目结构

```
CampusBeast/
├── beast-common/                  # 公共基础模块
│   ├── beast-common-core/         #   核心工具（BaseEntity、异常、响应体、Feign 契约）
│   ├── beast-common-mybatis/      #   MyBatis-Plus 配置（多租户、分页、乐观锁）
│   ├── beast-common-feign/        #   Feign 拦截器（租户 ID 透传）
│   ├── beast-common-redis/        #   Redisson 配置
│   ├── beast-common-log/          #   访问日志 AOP
│   └── beast-common-sms/          #   短信服务自动装配
├── beast-api/                     # 跨服务 Feign 客户端接口与 Fallback 降级
├── beast-nacos/                   # 注册/配置中心（Nacos 2.5.1 单机模式）
├── beast-gateway/                 # API 网关 (8080)
├── beast-auth/                    # 认证服务 (8081)
├── beast-user/                    # 用户服务 (8082)
├── beast-class/                   # 班级服务 (8083)
├── beast-pet/                     # 神兽服务 (8084)
├── beast-task/                    # 任务服务 (8085)
├── beast-story/                   # 剧情服务 (8086)
├── beast-ai/                      # AI 服务 (8087)
├── beast-shop/                    # 小卖部/抽奖 (8088)
├── beast-web/                     # 前端（Vue 3 + Vite + Element Plus + Vant 4）
│   ├── src/
│   │   ├── api/                   #   接口调用
│   │   ├── layouts/               #   布局（Admin / Mobile / Screen）
│   │   ├── router/                #   路由（含角色守卫）
│   │   ├── stores/                #   Pinia 状态管理
│   │   ├── utils/                 #   Axios 封装
│   │   └── views/                 #   页面（teacher / student / parent / screen / auth）
│   ├── nginx.conf                 #   Nginx 配置（SPA + API 反代）
│   └── Dockerfile                 #   多阶段构建
├── docs/                          # 项目文档
│   ├── 01-产品需求.md
│   ├── 02-系统架构设计.md
│   └── 03-数据库设计.md
├── sql/                           # 数据库脚本
│   └── init.sql
├── docker-compose.yml             # 全栈容器编排
└── README.md
```
