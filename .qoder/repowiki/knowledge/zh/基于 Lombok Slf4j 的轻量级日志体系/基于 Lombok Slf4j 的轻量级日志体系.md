---
kind: logging_system
name: 基于 Lombok Slf4j 的轻量级日志体系
category: logging_system
scope:
    - '**'
source_files:
    - beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/annotation/AccessLog.java
    - beast-common/beast-common-log/src/main/java/com/campusbeast/common/log/aspect/AccessLogAspect.java
    - beast-common/beast-common-log/pom.xml
    - beast-class/src/main/resources/application.yml
    - beast-class/src/main/java/com/campusbeast/classs/service/impl/ScoreServiceImpl.java
---

## 日志系统概述

CampusBeast 项目采用基于 Lombok Slf4j 的轻量级日志体系，通过注解驱动的 AOP 切面实现统一的访问日志记录，结合各模块自定义的业务日志输出。

## 核心架构

### 1. 日志框架选择
- **日志门面**: SLF4J (通过 Lombok 的 @Slf4j 注解)
- **日志实现**: Logback (Spring Boot 默认集成)
- **AOP 框架**: AspectJ (用于请求日志拦截)

### 2. 核心组件

#### 访问日志注解 (@AccessLog)
位于 `beast-common-log` 模块，提供声明式访问日志记录能力：
- 标注在 Controller 方法上自动记录请求信息
- 支持接口描述字段，便于日志分类和检索

#### 访问日志切面 (AccessLogAspect)
实现请求全链路日志记录：
- 记录请求 URL、HTTP 方法、类名、方法名
- 自动计算并记录请求耗时
- 智能参数序列化，避免打印大对象和敏感信息
- 统一异常捕获和错误日志记录

### 3. 日志级别策略

**开发环境**:
- 全局设置为 DEBUG 级别 (`com.campusbeast: DEBUG`)
- 详细记录 SQL 执行、租户上下文设置等调试信息

**生产环境**:
- 建议调整为 INFO 或 WARN 级别
- 保留关键业务操作和异常信息

### 4. 日志格式规范

#### 访问日志格式
```
[接口描述] 开始调用: GET /api/users | UserController.getUser | 参数: [1, "张三"]
[接口描述] 调用成功: GET /api/users | 耗时: 45ms
[接口描述] 调用异常: POST /api/orders | 耗时: 120ms | 异常: 库存不足
```

#### 业务日志格式
```java
log.info("学生[{}]积分变化：{} → {}，来源：{}", studentId, beforeScore, newScore, source);
log.error("AI故事生成失败: {}", e.getMessage());
log.warn("当前线程未设置租户 ID，使用默认值 0");
```

### 5. 特殊处理机制

#### 参数安全过滤
- HttpServletRequest 对象不直接打印，仅显示类型标识
- 大对象使用类名 + 内存地址代替完整内容
- 字符串参数进行引号包裹，便于识别

#### 租户上下文日志
- 租户过滤器中记录租户 ID 设置过程
- 未设置租户时输出警告日志
- 支持调试模式下的详细租户信息输出

### 6. 配置管理

每个微服务模块的 `application.yml` 中都包含独立的日志配置：
```yaml
logging:
  level:
    com.campusbeast: DEBUG
```

## 使用规范

### 开发者指南
1. **Controller 层**: 对重要接口添加 `@AccessLog` 注解
2. **Service 层**: 使用 `@Slf4j` 注解注入日志器
3. **日志级别选择**:
   - `info`: 关键业务操作、状态变更
   - `warn`: 异常情况但不影响业务流程
   - `error`: 系统异常、外部调用失败
   - `debug`: 调试信息、详细执行流程

### 最佳实践
- 避免在循环中频繁输出日志
- 敏感信息（密码、密钥）必须脱敏处理
- 使用参数化日志而非字符串拼接
- 为复杂业务操作添加结构化日志字段

## 扩展性设计

该日志体系具有良好的扩展性：
- 可通过新增注解实现特定场景的日志记录
- 支持自定义日志格式和输出目标
- 易于集成第三方日志收集系统（如 ELK、SkyWalking）
- 可结合 MDC 实现分布式链路追踪