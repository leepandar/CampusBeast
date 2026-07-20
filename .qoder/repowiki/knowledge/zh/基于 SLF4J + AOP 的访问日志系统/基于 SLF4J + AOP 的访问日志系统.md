---
kind: logging_system
name: 基于 SLF4J + AOP 的访问日志系统
category: logging_system
scope:
    - '**'
source_files:
    - beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/annotation/AccessLog.java
    - beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/aspect/AccessLogAspect.java
    - beast-common/beast-common-log/pom.xml
    - beast-class/src/main/resources/application.yml
---

本仓库采用 Spring Boot 内置的 SLF4J 作为日志门面，配合 Lombok 的 `@Slf4j` 注解在各业务模块中统一输出结构化日志。同时通过独立公共模块 `beast-common-log` 提供基于 AOP 的访问日志能力，形成“通用日志 + 切面审计”的双层体系。

**1. 日志框架与依赖**
- 日志门面：SLF4J（由 Spring Boot Starter 引入）
- 日志实现：Logback（Spring Boot 默认）
- 注入方式：Lombok `@Slf4j` 注解，所有使用处均通过 `log.info/error/debug` 调用
- 无自定义 Logback XML 配置，各服务在 `application.yml` 中以 `logging.level.com.campusbeast: DEBUG` 控制包级别日志级别

**2. 核心组件**
- `beast-common-log` 模块提供统一的访问日志能力，包含：
  - `@AccessLog` 注解：标注在 Controller 方法上，支持传入接口描述字段 `value`
  - `AccessLogAspect` 切面：围绕被注解方法执行，自动记录请求 URL、HTTP 方法、类名、方法名、参数摘要、耗时以及成功/异常结果
- 切面通过 `RequestContextHolder` 获取当前 HTTP 请求上下文，对参数进行安全过滤（跳过 HttpServletRequest、大对象仅打印类型+hash）

**3. 架构与约定**
- 日志输出格式为纯文本拼接字符串，关键字段以 `|` 分隔，便于外部采集工具解析
- 日志级别约定：正常流程用 `info`，异常捕获用 `error`，调试信息用 `debug`（如 `ScoreServiceImpl` 中的积分变化日志）
- 每个微服务模块（class/pet/user/shop/task/story/auth/ai/gateway）均遵循相同的 `logging.level.com.campusbeast: DEBUG` 策略
- 切面尚未被任何 Controller 实际使用（仓库中未发现 `@AccessLog` 的使用点），属于已定义但未启用的基础设施

**4. 开发者规范**
- 在需要记录请求访问日志的 Controller 方法上添加 `@AccessLog("接口描述")` 注解
- 在 Service 层关键路径使用 `@Slf4j` 注入 logger，按 info/error 语义输出业务事件
- 避免在日志中直接打印敏感数据或超大对象；如需结构化字段，建议自行封装 JSON 字符串后输出
- 日志级别统一通过 `application.yml` 的 `logging.level.com.campusbeast` 控制，不在代码中硬编码级别