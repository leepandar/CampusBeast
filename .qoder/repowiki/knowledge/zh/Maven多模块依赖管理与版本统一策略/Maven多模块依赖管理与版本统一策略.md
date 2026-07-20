---
kind: dependency_management
name: Maven多模块依赖管理与版本统一策略
category: dependency_management
scope:
    - '**'
source_files:
    - pom.xml
    - beast-common/pom.xml
    - beast-gateway/pom.xml
    - beast-auth/pom.xml
    - beast-common/beast-common-core/pom.xml
    - beast-ui/package.json
---

## 依赖管理系统概述

CampusBeast 项目采用 **Maven 多模块架构**进行后端依赖管理，结合 **npm/yarn** 管理前端依赖。项目通过集中式的版本管理和依赖声明，确保整个微服务工程的依赖一致性和可维护性。

## 核心架构设计

### Maven 父工程统一管理
- **根 POM 文件** (`pom.xml`) 作为顶层父工程，继承 `spring-boot-starter-parent:3.3.0`
- 使用 `<dependencyManagement>` 标签集中管理所有第三方库的版本号
- 定义统一的 `<properties>` 属性管理版本号，包括 Spring Cloud、MyBatis-Plus、Sa-Token 等关键组件

### 模块化依赖分层
项目采用清晰的依赖层次结构：
```
campus-beast (根工程)
├── beast-common (公共模块聚合)
│   ├── beast-common-core (基础实体、工具类)
│   ├── beast-common-mybatis (数据库配置)
│   ├── beast-common-feign (Feign客户端配置)
│   ├── beast-common-redis (Redis工具类)
│   ├── beast-common-log (日志切面)
│   └── beast-common-sms (短信服务)
├── beast-api (Feign接口聚合)
└── 各业务微服务模块
```

## 关键依赖管理策略

### 1. 版本集中管理
在根 POM 中统一定义版本属性：
- `spring-cloud.version: 2023.0.2`
- `spring-cloud-alibaba.version: 2023.0.1.0`
- `mybatis-plus.version: 3.5.5`
- `sa-token.version: 1.45.0`
- `lombok.version: 1.18.32`

### 2. BOM 依赖管理
通过 `<dependencyManagement>` 引入 Spring Cloud 和 Spring Cloud Alibaba 的 BOM：
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-dependencies</artifactId>
    <version>${spring-cloud.version}</version>
    <type>pom</type>
    <scope>import</scope>
</dependency>
```

### 3. 内部模块版本控制
所有内部模块使用 `${project.version}` 引用统一版本，避免版本碎片化。

### 4. 前端依赖管理
beast-ui 模块使用标准的 npm 包管理：
- `package.json` 定义依赖版本
- `package-lock.json` 锁定具体版本
- 使用 Vue 3 + Vite 技术栈

## 依赖声明规范

### 子模块依赖引用规则
- **不重复声明版本号**：子模块仅声明依赖坐标，版本号由父工程统一管理
- **合理使用 scope**：如 Lombok 使用 `provided` scope
- **最小化依赖范围**：只声明必要的依赖，避免传递依赖污染

### 公共模块依赖隔离
- `beast-common-*` 模块保持轻量，仅包含通用功能
- 业务模块通过组合多个 common 模块获得所需能力
- 避免循环依赖，明确模块间依赖方向

## 构建与打包策略

### Maven 插件配置
- 使用 `spring-boot-maven-plugin` 进行打包
- 配置 `maven-compiler-plugin` 指定 Java 21 编译环境
- 排除 Lombok 从最终包中打包

### 多模块构建
根工程通过 `<modules>` 标签声明所有子模块，支持增量构建和并行编译。

## 最佳实践建议

1. **版本升级流程**：优先更新根 POM 中的版本号，然后验证各模块兼容性
2. **依赖冲突解决**：使用 `mvn dependency:tree` 分析依赖树，通过 `<exclusions>` 解决冲突
3. **私有仓库集成**：当前未配置私有仓库，建议集成 Nexus 或 Artifactory 管理内部构件
4. **安全扫描**：建议集成 OWASP Dependency-Check 进行依赖漏洞扫描
5. **前端依赖更新**：定期运行 `npm audit` 检查前端依赖安全问题