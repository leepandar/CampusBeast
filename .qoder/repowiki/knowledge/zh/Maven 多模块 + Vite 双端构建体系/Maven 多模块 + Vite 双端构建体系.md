---
kind: build_system
name: Maven 多模块 + Vite 双端构建体系
category: build_system
scope:
    - '**'
source_files:
    - pom.xml
    - beast-common/pom.xml
    - beast-gateway/pom.xml
    - beast-ui/package.json
    - beast-ui/vite.config.ts
---

本仓库采用前后端分离的双构建体系：后端基于 Maven 多模块聚合工程，前端使用 Vite + Vue 3 独立构建。

## 后端构建（Maven）

- 根 POM `pom.xml` 作为父工程，继承 spring-boot-starter-parent:3.3.0，统一声明 Java 21、Spring Cloud 2023.0.2、Spring Cloud Alibaba 2023.0.1.0、MyBatis-Plus 3.5.5、Sa-Token 1.45.0 等核心版本，并通过 dependencyManagement 集中管控所有子模块依赖与内部公共包版本。
- 模块划分：顶层包含 beast-common（再细分为 core/mybatis/feign/redis/log/sms 六个子包）、beast-api、以及网关 beast-gateway、认证 beast-auth、用户 beast-user、班级 beast-class、宠物 beast-pet、任务 beast-task、故事 beast-story、AI beast-ai、小卖部 beast-shop 共 10 个业务模块。
- 编译插件：通过 maven-compiler-plugin 3.11.0 强制 source/target=21、UTF-8 编码；spring-boot-maven-plugin 在 pluginManagement 中排除 Lombok，避免打包进最终 jar。
- Nacos 配置：各服务模块均提供 bootstrap.yml，结合 spring-cloud-starter-alibaba-nacos-config 实现外部化配置加载。
- 打包产物：每个业务模块各自生成可执行 Spring Boot jar，由网关统一入口。

## 前端构建（Vite）

- 工具链位于 beast-ui/，使用 vite.config.ts 定义开发服务器（端口 3000，/api 代理到 http://localhost:8080）、路径别名 @ → /src，脚本命令 dev/build/preview 分别对应 vite、vue-tsc -b && vite build、vite preview。
- 输出目录：npm run build 产出静态资源至 dist/，可直接由 Nginx 或任意静态服务器托管。

## 当前缺失的环节

- 未发现 Dockerfile、docker-compose、GitHub Actions/Jenkinsfile、Makefile、build.sh、deploy.sh 等容器化或 CI/CD 脚本。
- 未发现 .github/workflows、.gitlab-ci.yml、Jenkinsfile 等持续集成配置。
- 未使用 Makefile 或 shell 脚本封装构建流程。

因此，该仓库目前仅停留在本地 Maven/Vite 构建阶段，尚未引入容器化与自动化发布流水线。