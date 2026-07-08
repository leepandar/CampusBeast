## 1. 使用的系统与方式
- 构建工具：Maven（聚合工程，packaging=pom）
- 父 POM 通过 `<parent>` 继承 Spring Boot 3.3.0 的 `spring-boot-starter-parent`，并引入 Spring Cloud 2023.0.2、Spring Cloud Alibaba 2023.0.1.0 的 BOM。
- 所有第三方库的版本集中在根 `pom.xml` 的 `<properties>` 与 `<dependencyManagement>` 中统一声明，子模块仅声明 groupId/artifactId，不写 version。
- 内部模块间依赖（beast-common、beast-auth、beast-user 等）也在根 POM 的 `<dependencyManagement>` 中以 `${project.version}` 锁定，保证全仓库版本一致。
- 未使用 Maven 私有仓库或镜像配置，默认从中央仓库拉取；未发现 lockfile（如 `maven-dependency-plugin` 生成的 `dependency-reduced-pom.xml` 或 `mvn dependency:go-offline` 产物），也未见 vendor 策略。

## 2. 关键文件
- `pom.xml` — 聚合工程根 POM，定义 Java 21、Spring Boot/Cloud/Alibaba 版本、公共依赖 BOM 及所有第三方库版本。
- `beast-common/pom.xml` — 公共基础包，暴露 R 响应体、异常处理、Feign Client 契约、MyBatis-Plus 基类等，被其他业务模块直接依赖。
- `beast-gateway/pom.xml` — 网关模块，依赖 Nacos Discovery/Config、Sentinel、LoadBalancer、Sa-Token Reactor 版。
- `beast-auth/pom.xml` — 认证服务，依赖 Sa-Token、Redis、OpenFeign、Nacos、Actuator/Prometheus 等。
- 其余业务模块（beast-user、beast-class、beast-pet、beast-task、beast-story、beast-ai）均遵循相同模式：继承父 POM，按需引入 starter，不显式声明版本。

## 3. 架构与约定
- 分层依赖模型：根 POM → 各业务模块 → beast-common。beast-common 作为“契约层”提供跨服务 Feign Client 与通用类，避免重复定义接口。
- 版本管理采用“双 BOM + properties”模式：
  - Spring Cloud BOM (`spring-cloud-dependencies`) 与 Spring Cloud Alibaba BOM (`spring-cloud-alibaba-dependencies`) 负责生态内组件兼容。
  - 非生态组件（mybatis-plus、sa-token、druid、redisson、xxl-job、seata、skywalking、lombok 等）在 `<properties>` 中集中声明，在 `<dependencyManagement>` 中引用。
- 模块版本统一为 `1.0.0-SNAPSHOT`，由 `${project.version}` 驱动，新增模块后需在根 POM 的 `<modules>` 与 `<dependencyManagement>` 中同步注册。
- Lombok 标记为 `provided`，并通过 `spring-boot-maven-plugin` 的 `<excludes>` 排除打包，避免污染运行期依赖。
- 部分依赖存在“重复声明”现象：例如 `sa-token-spring-boot3-starter` 已在根 POM 的 `<dependencyManagement>` 中声明，但 `beast-auth/pom.xml` 再次以 `${sa-token.version}` 显式声明；`beast-gateway` 对 `sa-token-reactor-spring-boot3-starter` 和 `sa-token-redis-jackson` 也显式带版本。建议统一收敛到根 POM 的 `<dependencyManagement>`，子模块不再写 version。
- `beast-common/pom.xml` 中对 `fastjson` 使用了硬编码版本 `2.0.51`，未纳入根 POM 的 `<properties>`，与其他依赖风格不一致。

## 4. 开发者应遵守的规则
1. **禁止在子模块中写版本号**：新增依赖时只声明 groupId/artifactId，版本由根 POM 的 `<properties>` 与 `<dependencyManagement>` 控制。
2. **新增第三方库必须先在根 POM 登记**：在 `<properties>` 中定义版本变量，在 `<dependencyManagement>` 中声明，再在子模块中引用。
3. **新增内部模块需三处同步更新**：根 POM 的 `<modules>`、`<dependencyManagement>` 中的模块条目，以及发布时的版本号策略。
4. **保持依赖 scope 语义正确**：Lombok 使用 `provided`，测试依赖使用 `test`，避免将编译期工具打入运行包。
5. **谨慎引入新的 JSON/序列化库**：当前已同时出现 Jackson（Spring Boot 默认）、Fastjson（beast-common 显式引入），建议评估是否统一为一种，避免序列化行为差异。
6. **避免在业务模块中重复声明生态内 starter 的版本**：如 Sa-Token、MyBatis-Plus、Druid、Redisson 等，全部收敛到根 POM 管理。
7. **升级路径**：升级 Spring Boot/Cloud/Alibaba 时需检查 BOM 兼容性矩阵，并在根 POM 中一次性调整对应 `<properties>`，再由 CI 验证全模块编译通过。
8. **私有仓库/镜像**：当前未配置任何 `<repositories>` 或 `<pluginRepositories>`，若后续引入企业私有包，应在根 POM 的 `<repositories>` 中集中声明，而非在各子模块中分散配置。