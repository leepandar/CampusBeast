---
kind: configuration_system
name: 基于 Nacos 的配置中心与 Spring Boot 配置体系
category: configuration_system
scope:
    - '**'
source_files:
    - beast-auth/src/main/resources/bootstrap.yml
    - beast-auth/src/main/resources/application.yml
    - beast-gateway/src/main/resources/application.yml
    - beast-ai/src/main/resources/application.yml
    - beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/properties/SmsProperties.java
    - beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/config/SmsAutoConfiguration.java
    - beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java
    - beast-common/beast-common-mybatis/src/main/java/com/campusbeast/common/config/MyBatisPlusConfig.java
    - beast-common/beast-common-redis/src/main/java/com/campusbeast/common/redis/config/RedisConfig.java
    - beast-api/src/main/java/com/campusbeast/api/feign/config/BeastFeignClientConfig.java
---

## 1. 系统概览
本仓库采用 Spring Cloud + Nacos 的微服务架构，配置体系由两部分组成：
- 本地 application.yml：每个业务模块（beast-auth、beast-class、beast-pet、beast-shop、beast-story、beast-task、beast-user、beast-ai）均提供 application.yml，声明服务端口、数据源、Redis、Sentinel、Sa-Token、日志级别等运行时参数。
- Nacos 配置中心：通过 bootstrap.yml 指定 spring.cloud.nacos.config.server-addr、namespace=campus-beast、group=DEFAULT_GROUP、file-extension=yml，在应用启动早期从 Nacos 拉取共享配置；同时 discovery 也指向同一 Nacos 实例完成服务注册发现。
网关（beast-gateway）除上述通用配置外，还集中维护所有下游服务的路由规则（spring.cloud.gateway.routes），以 /api/{service}/** 为前缀统一转发到对应微服务。

## 2. 关键文件与包
- 各模块 src/main/resources/application.yml：服务级运行配置（端口、数据库、缓存、限流、监控、日志）。
- 各模块 src/main/resources/bootstrap.yml：Nacos 配置/发现连接信息（仅含 server-addr、namespace、group、file-extension）。
- beast-common/beast-common-sms/properties/SmsProperties.java：使用 @ConfigurationProperties(prefix="beast.sms") 绑定短信厂商配置，并通过 SmsAutoConfiguration 的 @ConditionalOnProperty(name="beast.sms.type", havingValue="aliyun/tencent") 实现按类型自动装配不同实现。
- beast-ai/src/main/java/.../config/AiConfig.java：使用 @ConfigurationProperties(prefix="ai") 将 AI 接口密钥、模型、温度等参数注入到业务代码。
- beast-common/beast-common-mybatis/config/MyBatisPlusConfig.java：通过 Java Config 装配多租户、分页、乐观锁拦截器，属于“代码化配置”。
- beast-common/beast-common-redis/config/RedisConfig.java：定义 RedisTemplate 序列化策略（Key 用 String，Value 用 JSON）。
- beast-api/.../BeastFeignClientConfig.java：@EnableFeignClients(basePackages="com.campusbeast.api.feign") 集中启用 Feign 客户端扫描。
- beast-auth/.../SaTokenConfig.java：实现 Sa-Token 的权限/角色加载逻辑，依赖 Feign 远程获取用户角色。
- beast-gateway/.../application.yml：集中定义所有路由、StripPrefix、Sentinel fallback 等网关级配置。

## 3. 架构与设计约定
- 分层加载顺序：bootstrap.yml → Nacos 远程配置 → application.yml，遵循 Spring Cloud Bootstrap 优先级，确保 Nacos 中的共享配置优先覆盖本地默认值。
- 命名空间隔离：所有服务统一使用 namespace: campus-beast，便于多环境（dev/test/prod）通过不同 namespace 隔离配置。
- 属性绑定规范：公共能力（如短信）在 beast-common-* 子模块中以 @ConfigurationProperties + @EnableConfigurationProperties 暴露，业务模块只需引入依赖并在 Nacos 中写入 beast.sms.* 即可生效；AI 等单模块配置则直接在各自 application.yml 下以 ai.* 前缀声明。
- 条件装配：通过 @ConditionalOnProperty 根据配置项动态选择实现类（如短信厂商），避免硬编码分支。
- 网关集中式路由：所有 /api/* 路由集中在 gateway 的 application.yml 中维护，配合 lb:// 协议利用 Nacos 服务发现进行负载均衡。

## 4. 开发者应遵守的规则
1. 新增外部依赖配置：若被多个模块复用，应在 beast-common-* 下新建 properties 类并使用 @ConfigurationProperties(prefix="xxx")，再通过 @EnableConfigurationProperties 或 @Import 暴露；否则在业务模块内直接写 @ConfigurationProperties。
2. 敏感信息上移：数据库密码、第三方 API Key（如 ai.api-key、beast.sms.aliyun.accessKeySecret）不应出现在本地 application.yml，而应放入 Nacos 对应 namespace 的配置文件中。
3. 保持 bootstrap.yml 极简：只保留 Nacos 连接信息，不要在此处放置业务配置，以免破坏“远程优先”的加载语义。
4. 路由变更走 gateway：新增或修改服务路由时，统一编辑 beast-gateway/src/main/resources/application.yml 的 spring.cloud.gateway.routes 列表，并遵循 /api/{service}/** 前缀约定。
5. 配置项命名一致性：同类型配置使用相同前缀（如 beast.sms.*、ai.*、sa-token.*、sentinel.transport.*），方便在 Nacos 中按前缀分组管理。