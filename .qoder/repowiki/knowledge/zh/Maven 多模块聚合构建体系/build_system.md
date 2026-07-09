## 构建系统与依赖管理

本项目采用 Maven 多模块聚合工程，以 Spring Boot 3.3.0 + Spring Cloud 2023.0.2 为基座，通过父 POM 统一管理所有子模块的依赖版本与构建插件。

### 1. 核心系统/工具
- 构建工具: Maven（无 Makefile、Dockerfile、CI 流水线等外部构建脚本）
- 打包方式: spring-boot-maven-plugin 将每个微服务独立打包为可执行 JAR
- Java 版本: 统一使用 Java 21（source/target 均设为 21）
- 编码: UTF-8

### 2. 关键文件与结构
- 根 POM (pom.xml): 定义 packaging=pom 作为聚合器，声明 9 个子模块（beast-common、beast-gateway、beast-auth、beast-user、beast-class、beast-pet、beast-task、beast-story、beast-ai），并通过 dependencyManagement 集中锁定第三方依赖版本。
- 各业务模块 POM: 仅继承父 POM，不重复声明版本号，直接引用被管理的依赖坐标。

### 3. 架构与约定
- 依赖版本集中管控: 所有公共依赖（Spring Cloud、Spring Cloud Alibaba、MyBatis-Plus、Sa-Token、Druid、Redisson、XXL-Job、Seata、SkyWalking、Lombok 等）均在根 POM 的 properties 中声明变量，并在 dependencyManagement 中引入 BOM 或显式版本，子模块无需指定 version。
- 模块间依赖: 业务模块通过 dependencyManagement 声明对 beast-common 及其他兄弟模块的依赖，确保同一仓库内模块版本一致（统一 ${project.version}）。
- 构建插件统一配置:
  - maven-compiler-plugin 固定 source/target=21、encoding=UTF-8
  - spring-boot-maven-plugin 排除 Lombok 避免打入最终包
- 测试依赖: 仅在根 POM 声明 spring-boot-starter-test，子模块按需引入

### 4. 开发者应遵循的规则
1. 新增依赖时必须在根 POM 的 properties 和 dependencyManagement 中声明，子模块只写 groupId/artifactId，禁止在子模块中写 version。
2. 新增业务模块时需在根 POM 的 modules 中注册，并可在 dependencyManagement 中声明其对外依赖坐标。
3. 不要在各子模块中覆盖编译插件配置，保持 Java 21 + UTF-8 的一致性。
4. 当前仓库未包含 Dockerfile、CI 流水线、Makefile 等部署脚本；如需容器化或 CI，应在仓库根目录新增对应文件并纳入版本控制。
5. 发布流程: 修改根 POM 的 version 后，所有子模块同步变更，再执行 mvn clean install 完成全量构建与本地安装。