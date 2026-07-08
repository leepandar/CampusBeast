本项目采用 Maven 多模块聚合工程组织构建，根 pom.xml 作为父 POM 统一管理版本与插件，通过 modules 声明全部 9 个子模块（beast-common、beast-gateway、beast-auth、beast-user、beast-class、beast-pet、beast-task、beast-story、beast-ai），子模块仅继承父 POM 并通过依赖引入公共包。

核心构建机制：
- 父 POM 继承 spring-boot-starter-parent:3.3.0，统一 Java 21、Spring Cloud 2023.0.2、Spring Cloud Alibaba 2023.0.1.0 等生态版本；所有第三方依赖在 dependencyManagement 中集中声明，子模块按需引用而不重复指定版本。
- 使用 spring-boot-maven-plugin 打包为可执行 JAR，并排除 Lombok 编译期依赖；maven-compiler-plugin 锁定 source/target=21、编码 UTF-8。
- 子模块的 version 字段均写死为 1.0.0-SNAPSHOT，未使用 ${project.version} 引用父 POM 版本，导致父子版本耦合但无法自动联动更新。

模块依赖边界：
- beast-common 不依赖任何业务模块，仅提供通用响应体 R.java、全局异常处理、MyBatis-Plus 基类、雪花 ID/密码工具以及各下游服务的 Feign Client 及 Fallback 实现，被其余业务模块直接依赖。
- 网关 beast-gateway 依赖 Nacos Discovery、Sentinel、LoadBalancer、Sa-Token Reactor 版与 Redis，承担鉴权与熔断职责。
- 业务服务模块（user/class/pet/task/story/ai/auth）均依赖 beast-common + Nacos 注册/配置 + Sentinel，部分模块额外引入 MyBatis-Plus、Sa-Token、Actuator+Prometheus 等能力。

当前缺失的构建环节：
- 仓库中未发现 Dockerfile、docker-compose、CI/CD 流水线（GitHub Actions / GitLab CI / Jenkinsfile）、Makefile 或自定义构建脚本，因此不存在容器化打包与自动化发布流程。
- 未启用 maven-enforcer-plugin、maven-checkstyle-plugin、jacoco 等质量与合规插件，也未配置多环境 profile（dev/test/prod）。

开发者应遵循的规则：
- 新增微服务时，在根 pom.xml 的 modules 中注册模块，并在 dependencyManagement 中声明其 artifactId 以便其他模块以 ${project.version} 引用。
- 所有第三方依赖应在父 POM 的 properties 与 dependencyManagement 中统一定义，子模块只写 groupId/artifactId，禁止硬编码版本号。
- 保持 beast-common 无业务耦合，跨服务契约（Feign Client、DTO、枚举）应放在该模块下维护。
- 如需引入新中间件（如 Seata、SkyWalking、XXL-Job），先在父 POM 的 properties 中声明版本并在 dependencyManagement 中管理，再在需要它的子模块中引入对应 starter。