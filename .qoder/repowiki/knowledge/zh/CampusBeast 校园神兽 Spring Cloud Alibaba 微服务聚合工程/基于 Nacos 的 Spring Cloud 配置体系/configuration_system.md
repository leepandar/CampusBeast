## 系统概览
本仓库采用 Spring Cloud Alibaba + Nacos 的微服务架构，配置体系由 **本地 application.yml**（开发期默认值）与 **Nacos 配置中心**（运行时覆盖）两层组成，通过 `bootstrap.yml` 在应用启动早期拉取远程配置。

## 加载顺序与分层
1. **bootstrap.yml**：每个模块 `src/main/resources/bootstrap.yml` 固定包含 `spring.application.name`、`spring.cloud.nacos.config.server-addr`、`namespace=campus-beast`、`group=DEFAULT_GROUP`、`file-extension=yml`。Spring Boot 启动时优先加载该文件，从而先连接 Nacos 获取远程配置。
2. **application.yml**：各模块本地配置文件提供端口、数据源、Redis、Sa-Token、Sentinel、Actuator、日志等默认值，作为 Nacos 未覆盖时的兜底。
3. **Nacos 配置项**：按 `beast-{service}.yml` 命名规则发布到 `campus-beast` 命名空间下，用于覆盖数据库地址、密码、第三方 API Key 等环境相关参数。
4. **环境变量 / JVM 参数**：未被显式声明，当前所有敏感信息均硬编码在本地 `application.yml` 中（如 MySQL root/password），尚未接入 Nacos Secret 或外部密钥管理。

## 关键约定与模式
- **统一命名空间**：所有服务共享 `namespace=campus-beast`，避免多环境隔离。
- **统一 Group**：`group=DEFAULT_GROUP`，暂未按业务域拆分 Group。
- **统一扩展名**：`file-extension=yml`，禁止混用 properties/yaml。
- **配置类绑定**：仅 AI 服务使用 `@ConfigurationProperties(prefix = "ai")` 将 `ai.apiKey/apiUrl/model/maxTokens/temperature` 绑定为强类型 Bean；其余配置均以原生 `spring.*` 前缀形式直接生效。
- **网关路由集中化**：`beast-gateway/application.yml` 内以 `spring.cloud.gateway.routes[*]` 声明全部下游路由，并统一挂载 Sentinel 降级过滤器与 `StripPrefix=1`。
- **鉴权配置复用**：Sa-Token 的 `token-name`、`timeout`、`is-read-header` 等参数在各模块 `application.yml` 中重复声明，未抽取公共配置项。
- **MyBatis-Plus 全局策略**：逻辑删除字段 `deleted`、驼峰映射、时间戳填充等通过 `mybatis-plus.global-config.db-config.*` 及 `MyBatisPlusMetaHandler` 组件统一注入，不依赖外部配置。

## 开发者规范
- 新增微服务必须提供 `bootstrap.yml`，且 `spring.application.name` 与 Nacos 中发布的配置文件名保持一致。
- 生产环境敏感信息（数据库密码、Redis 密码、AI API Key）应迁移至 Nacos 配置中心或 KMS，不得留在本地 `application.yml`。
- 如需新增可配置属性，优先使用 `@ConfigurationProperties` 强类型绑定，并在对应模块的 `application.yml` 中给出默认值。
- 网关新增路由时，同步在 `beast-gateway/application.yml` 的 `routes` 列表中添加条目，保持路径前缀 `/api/{service}/**` 的一致性。
- 若需跨模块共享配置，可在 Nacos 中以 `shared-${env}.yml` 形式发布并通过 `spring.cloud.nacos.config.shared-configs` 引用（当前仓库尚未启用此能力）。