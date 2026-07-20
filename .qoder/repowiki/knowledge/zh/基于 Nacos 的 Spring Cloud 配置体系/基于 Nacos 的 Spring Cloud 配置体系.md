---
kind: configuration_system
name: 基于 Nacos 的 Spring Cloud 配置体系
category: configuration_system
scope:
    - '**'
source_files:
    - pom.xml
    - beast-ai/src/main/resources/bootstrap.yml
    - beast-auth/src/main/resources/bootstrap.yml
    - beast-class/src/main/resources/bootstrap.yml
    - beast-gateway/src/main/resources/bootstrap.yml
    - beast-ai/src/main/resources/application.yml
    - beast-auth/src/main/resources/application.yml
    - beast-class/src/main/resources/application.yml
    - beast-gateway/src/main/resources/application.yml
    - beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/properties/SmsProperties.java
    - beast-common/beast-common-sms/src/main/java/com/campusbeast/common/sms/config/SmsAutoConfiguration.java
    - beast-ai/src/main/java/com/campusbeast/ai/config/AiConfig.java
---

## 系统概览

本项目采用 Spring Cloud Alibaba + Nacos 作为统一的配置中心与注册中心，所有微服务通过 bootstrap.yml 连接 Nacos 获取运行时配置，并通过 application.yml 声明本地默认值。

## 加载顺序与分层

1. bootstrap.yml（引导配置）：每个服务模块在 src/main/resources/bootstrap.yml 中固定包含以下最小配置：
   - spring.application.name：服务名，与 Nacos 配置 Data ID 对应
   - spring.cloud.nacos.config.server-addr：Nacos 地址（默认 localhost:8848）
   - spring.cloud.nacos.config.namespace：命名空间（统一为 campus-beast）
   - spring.cloud.nacos.config.group：分组（统一为 DEFAULT_GROUP）
   - spring.cloud.nacos.config.file-extension：文件扩展名（yml）

2. application.yml（应用配置）：各服务在 application.yml 中提供本地开发默认值，包括端口、数据库、Redis、Sentinel、Sa-Token、日志级别等。当 Nacos 中存在同名配置时，Nacos 覆盖本地值。

3. Nacos 远程配置：实际生产/测试环境的敏感配置（数据库密码、第三方 API Key、短信密钥等）应放在 Nacos 中，Data ID 格式为 ${spring.application.name}.yml。

## 配置属性绑定方式

项目使用两种方式进行配置绑定：

### @ConfigurationProperties 类型安全绑定
- beast-common-sms: SmsProperties 类以 @ConfigurationProperties(prefix = "beast.sms") 绑定短信厂商配置，并通过 @EnableConfigurationProperties 在自动配置类中启用
- beast-ai: AiConfig 类以 @ConfigurationProperties(prefix = "ai") 绑定 AI 服务配置

### 自动配置 + 条件装配
- SmsAutoConfiguration 根据 beast.sms.type 的值动态选择阿里云或腾讯云实现，未指定时默认为 aliyun
- 通过 @ConditionalOnProperty 实现可选功能开关

## 公共配置抽取

共享能力通过 beast-common 子模块以 Spring Boot AutoConfiguration 形式暴露：
- beast-common-mybatis: MyBatis-Plus、多租户拦截器、全局异常处理
- beast-common-redis: Redisson 客户端配置
- beast-common-sms: 短信服务自动装配
- beast-common-log: 访问日志切面
- beast-common-feign: Feign 请求拦截器（透传租户信息）

各模块通过 META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports 声明自动配置类，业务模块只需引入依赖即可生效。

## 开发者规范

1. 新增配置项：在对应 Properties 类中添加字段并设置合理默认值，同时在 application.yml 中补充示例
2. 敏感配置：数据库密码、API Key、短信密钥等必须放入 Nacos，不得硬编码到代码或本地配置文件
3. 命名空间隔离：所有环境共用 campus-beast 命名空间，不同环境通过 Data ID 区分
4. 配置优先级：Nacos > application.yml > 代码默认值
5. 自动配置优先：公共能力通过 beast-common 子模块的 AutoConfiguration 提供，避免在各服务重复配置