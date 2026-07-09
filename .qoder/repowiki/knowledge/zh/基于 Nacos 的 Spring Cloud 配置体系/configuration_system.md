## 系统概述
CampusBeast 采用 Spring Cloud Alibaba + Nacos 作为统一的配置中心与服务发现平台，所有微服务通过 bootstrap.yml 在启动早期连接 Nacos Config，再加载远端 application.yml 完成运行时配置。

## 核心架构与约定
- 双文件分层：每个模块同时提供 bootstrap.yml（仅含 spring.application.name、nacos.config.server-addr/namespace/group/file-extension）和 application.yml（业务端口、数据源、Redis、MyBatis-Plus、Sa-Token、Sentinel、Actuator 等）。
- 命名空间隔离：所有服务统一使用 namespace: campus-beast，配合 group: DEFAULT_GROUP 实现环境级隔离。
- 动态刷新：Nacos 侧修改配置后，服务无需重启即可生效；当前代码未显式使用 @RefreshScope，但 Nacos 客户端默认支持热更新。
- 配置读取方式：除 AI 模块通过 @ConfigurationProperties(prefix = "ai") 绑定到强类型 Bean 外，其余服务直接依赖 Spring Boot 原生属性注入（如 server.port、spring.datasource.*、sa-token.*、sentinel.transport.*、management.*、logging.level.*）。
- 网关集中路由：beast-gateway/application.yml 内集中定义各业务服务的 routes 规则，并通过 StripPrefix=1 剥离 /api 前缀转发至下游。
- 健康检查与监控：所有服务开启 management.endpoints.web.exposure.include=* 并暴露 /actuator/health，便于编排层探测存活状态。

## 关键文件清单
- 各模块 src/main/resources/bootstrap.yml：Nacos Config 连接信息
- 各模块 src/main/resources/application.yml：本地运行时的完整配置（数据库、Redis、Sa-Token、Sentinel、日志级别等）
- beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java：AI 外部 API 密钥、模型、温度等参数通过 @ConfigurationProperties 强类型绑定
- beast-gateway/src/main/resources/application.yml：全局路由表、Sentinel dashboard 地址、Sa-Token 全局策略

## 开发者规范
1. 新增微服务时：复制任意模块的 bootstrap.yml 模板，仅修改 spring.application.name；将业务配置放入 application.yml。
2. 敏感信息：数据库密码、Redis 密码、AI apiKey 等应优先放在 Nacos 配置中心，避免硬编码进仓库中的 application.yml。
3. 命名空间：保持 namespace: campus-beast 不变，如需多环境（dev/test/prod）应在 Nacos 中按 namespace 划分，而非在代码里切换。
4. 配置热更新：若需对自定义属性做运行时刷新，请在对应 @ConfigurationProperties Bean 上添加 @RefreshScope。
5. 网关路由：新增服务需在 beast-gateway/application.yml 的 spring.cloud.gateway.routes 中添加对应条目，并遵循 /api/{service}/** 路径约定。