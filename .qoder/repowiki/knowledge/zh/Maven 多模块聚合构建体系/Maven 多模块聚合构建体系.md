---
kind: build_system
name: Maven 多模块聚合构建体系
category: build_system
scope:
    - '**'
source_files:
    - pom.xml
    - beast-common/pom.xml
    - beast-common/beast-common-core/pom.xml
    - beast-gateway/pom.xml
    - beast-ai/pom.xml
---

## 构建系统概览

本项目采用 **Maven 多模块聚合工程**，基于 Spring Boot 3.3.0 + Spring Cloud 2023.0.2 + Spring Cloud Alibaba 2023.0.1.0 技术栈，通过根 POM 统一管理所有子模块的依赖版本与构建配置。

## 核心架构

### 模块分层结构
- **beast-common**：共享能力聚合父模块，包含 6 个子模块（core、mybatis、feign、redis、log、sms）
- **beast-api**：跨服务 Feign 调用契约与降级实现
- **业务微服务**：beast-gateway、beast-auth、beast-user、beast-class、beast-pet、beast-task、beast-story、beast-ai、beast-shop

### 版本管理策略
根 POM 通过 `<dependencyManagement>` 集中声明所有第三方依赖版本，包括 MyBatis-Plus 3.5.5、Sa-Token 1.45.0、Druid 1.2.20、Redisson 3.26.1、XXL-Job 2.4.0、Seata 2.0.0、SkyWalking 9.7.0 等。所有子模块引用时不指定版本号，确保全仓版本一致性。

### 构建插件配置
- **maven-compiler-plugin 3.11.0**：统一 Java 21 编译环境，UTF-8 编码
- **spring-boot-maven-plugin**：在根 POM 中通过 `<pluginManagement>` 排除 Lombok，避免打包进最终产物
- 各业务模块 pom.xml 中直接声明 spring-boot-maven-plugin 即可继承根 POM 配置

### 构建命令
```bash
# 全仓构建
mvn clean install

# 跳过测试快速构建
mvn clean install -DskipTests

# 仅构建特定模块
mvn clean install -pl beast-common,beast-api -am
```

## 关键设计决策

1. **无 CI/CD 配置**：仓库中未发现 Dockerfile、docker-compose.yml、GitHub Actions、Jenkinsfile 等自动化部署配置
2. **无代码质量检查**：未集成 SonarQube、Checkstyle、Spotless、Jacoco 等代码质量工具
3. **无测试框架配置**：仅引入 spring-boot-starter-test，未见 JUnit 5、Mockito 或测试覆盖率配置
4. **本地开发模式**：通过 Nacos 进行服务注册发现与配置管理，支持多环境配置切换

## 开发者规范

- 新增模块需在根 POM 的 `<modules>` 中声明
- 依赖版本必须在根 POM 的 `<properties>` 中统一定义
- 业务模块只需声明依赖，无需重复配置 spring-boot-maven-plugin
- 公共模块按职责拆分为独立 artifact，通过 `beast-common` 聚合发布