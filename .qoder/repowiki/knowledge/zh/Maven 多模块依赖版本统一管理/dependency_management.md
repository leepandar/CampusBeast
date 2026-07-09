本仓库采用 Maven 多模块聚合工程，通过根 pom.xml 的 dependencyManagement 与 properties 实现第三方依赖版本的集中管控，各业务模块仅声明 groupId/artifactId，不写版本号。

1. 版本集中管理
- 根 POM 继承 spring-boot-starter-parent:3.3.0，并定义统一的 properties：java.version=21、spring-cloud.version=2023.0.2、spring-cloud-alibaba.version=2023.0.1.0、mybatis-plus.version=3.5.5、sa-token.version=1.45.0、druid.version=1.2.20、redisson.version=3.26.1、xxl-job.version=2.4.0、seata.version=2.0.0、skywalking.version=9.7.0、lombok.version=1.18.32、springdoc.version=2.3.0。
- 通过 dependencyManagement 引入 spring-cloud-dependencies 与 spring-cloud-alibaba-dependencies BOM，以及 MyBatis-Plus、Sa-Token、Druid、Redisson、XXL-Job、Seata、SkyWalking、SpringDoc 等关键组件的版本号，子模块引用时省略 version。
- 所有内部模块（beast-common、beast-gateway、beast-auth、beast-user、beast-class、beast-pet、beast-task、beast-story、beast-ai）在 dependencyManagement 中统一声明为 ${project.version}，保证跨模块版本一致。

2. 构建与插件约定
- 使用 spring-boot-maven-plugin 打包，并将 lombok 排除出最终 jar。
- maven-compiler-plugin 固定 source/target=21、编码 UTF-8。

3. 例外与风险点
- beast-common/pom.xml 中 fastjson:2.0.51 直接硬编码了版本号，未纳入根 POM 的 properties/dependencyManagement，存在与其他模块潜在版本冲突的风险。
- 未发现 .m2/settings.xml、私有 Nexus/阿里云镜像或 mvnw 配置，默认使用中央仓库；若团队有私有制品库需求，需在用户级 settings 或 CI 环境中补充。

4. 开发者应遵循的规则
- 新增第三方依赖时，先在根 POM 的 properties 中定义版本号，再在 dependencyManagement 中声明，子模块只写 groupId/artifactId。
- 禁止在业务模块 pom 中硬编码第三方依赖版本（除已存在的 fastjson 外，后续应迁移至统一管理）。
- 升级 Spring Cloud / Spring Cloud Alibaba 时，优先对齐官方兼容矩阵，避免混用不兼容的 BOM 版本。