---
kind: dependency_management
name: Maven 多模块依赖版本统一管理
category: dependency_management
scope:
    - '**'
source_files:
    - pom.xml
    - beast-common/pom.xml
    - beast-common/beast-common-core/pom.xml
    - beast-gateway/pom.xml
---

## 系统概述
本仓库采用 Maven 聚合工程 + `dependencyManagement` 集中声明依赖版本的策略，通过父 POM 统一管控 Spring Cloud、Spring Cloud Alibaba 及第三方库的版本，确保全仓微服务依赖一致。

## 核心机制
- **父 POM 继承**：根 `pom.xml` 继承 `spring-boot-starter-parent:3.3.0`，并声明 `<properties>` 集中定义所有第三方库版本（如 `spring-cloud.version=2023.0.2`、`mybatis-plus.version=3.5.5`、`sa-token.version=1.45.0` 等）。
- **BOM 导入**：在 `<dependencyManagement>` 中通过 `<scope>import</scope>` 引入 `spring-cloud-dependencies` 与 `spring-cloud-alibaba-dependencies` BOM，由官方对齐子组件版本。
- **内部模块版本锁定**：所有 `com.campusbeast:*` 内部模块（`beast-common-*`、`beast-api`、各业务服务）均在顶层 `<dependencyManagement>` 中以 `${project.version}` 声明，子模块引用时不写版本号。
- **公共能力分层**：`beast-common` 作为二级聚合父模块，再拆分为 `core`、`mybatis`、`feign`、`redis`、`log`、`sms` 六个子包，各自仅声明自身所需依赖，避免传递污染。

## 关键文件
- `pom.xml` — 根聚合 POM，集中管理所有外部依赖版本与内部模块列表
- `beast-common/pom.xml` — 共享库聚合父 POM，组织 `beast-common-*` 子模块
- 各业务模块 `*/pom.xml` — 仅声明自身依赖坐标，版本号由父 POM 提供

## 设计决策与约定
- **禁止子模块重复声明版本**：所有依赖在父 POM 的 `<dependencyManagement>` 中统一定义，子模块只写 groupId/artifactId。
- **Lombok 使用 `provided` scope**：编译期注解处理器，不参与运行时打包，已在根 `<build><pluginManagement>` 中排除。
- **无私有仓库配置**：未发现 `<repositories>` / `<mirror>` / `<server>` 配置，默认使用中央仓库；如需接入企业 Nexus/Artifactory，应在根 POM 或用户级 `settings.xml` 中补充。
- **无 lockfile**：Maven 未生成类似 `go.sum` / `package-lock.json` 的锁文件，依赖解析结果随本地仓库缓存变化，升级时需人工校验兼容性。
- **fastjson 硬编码版本**：`beast-common-core/pom.xml` 中对 `com.alibaba:fastjson` 直接写死 `2.0.51`，未纳入顶层 `<properties>`，属于例外情况，建议后续迁移至集中管理。