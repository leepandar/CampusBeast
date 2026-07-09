## 日志系统概述

CampusBeast 微服务聚合工程采用基于 Lombok @Slf4j 注解和 SLF4J API 的轻量级日志体系，通过 Spring Boot 默认的 Logback 实现进行日志输出。

## 技术栈与依赖

- **日志框架**: SLF4J (Simple Logging Facade for Java)
- **具体实现**: Logback (Spring Boot 默认集成)
- **注解支持**: Lombok @Slf4j 自动生成 logger 实例
- **版本管理**: 通过 Spring Boot Parent 统一管理，无需显式声明依赖

## 核心架构设计

### 1. 统一日志注解模式
所有需要日志记录的类使用 `@Slf4j` 注解，由 Lombok 在编译时生成对应的 logger 实例：
```java
@Slf4j
@Service
public class BeastServiceImpl {
    public void evolve(Long beastId) {
        log.info("神兽进化: beastId={}, species={}", beastId, species);
    }
}
```

### 2. 全局异常处理日志
在 `beast-common` 模块中定义了统一的异常处理器 `GlobalExceptionHandler`，集中记录各类异常信息：
- 业务异常：记录错误码和消息
- 参数校验异常：收集字段验证错误信息
- 非法参数异常：记录参数详情
- 系统异常：记录完整堆栈信息

### 3. 结构化日志格式
项目采用键值对格式的结构化日志，便于日志分析和检索：
- 关键业务操作：`log.info("神兽进化: beastId={}, species={}, stage={}->{}", ...)`
- 错误信息：`log.error("AI故事生成失败: {}", e.getMessage())`
- 调试信息：`log.debug("排行榜更新: classId={}, score={}", ...)`

## 日志级别策略

### 各模块配置差异
不同微服务根据功能特点配置不同的日志级别：

- **业务服务** (beast-pet, beast-user, beast-class 等): `com.campusbeast: DEBUG`
- **网关服务** (beast-gateway): `org.springframework.cloud.gateway: DEBUG`
- **认证服务** (beast-auth): `com.campusbeast: DEBUG`

### 日志级别使用规范
- **DEBUG**: 详细的调试信息，如排行榜计算、状态检查
- **INFO**: 重要的业务流程节点，如用户登录、任务完成、神兽进化
- **WARN**: 可恢复的异常情况，如外部服务调用失败降级
- **ERROR**: 严重错误，如数据库连接失败、业务逻辑异常

## 关键文件与位置

### 核心配置文件
- `beast-*/src/main/resources/application.yml`: 各模块日志级别配置
- `beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java`: 全局异常日志处理

### 典型使用示例
- `beast-pet/service/impl/BeastServiceImpl.java`: 业务日志记录
- `beast-task/service/impl/ClassTaskServiceImpl.java`: 任务处理日志
- `beast-story/service/impl/DailyStoryServiceImpl.java`: AI服务调用日志

## 开发规范与建议

### 1. 日志内容规范
- 使用占位符 `{}` 而非字符串拼接，提升性能
- 包含关键业务标识（如 userId、taskId、beastId）
- 错误日志必须包含完整的异常堆栈
- 避免记录敏感信息（密码、token、身份证号等）

### 2. 日志级别选择
- 正常业务流程使用 INFO 级别
- 临时调试信息使用 DEBUG 级别
- 潜在问题或降级处理使用 WARN 级别
- 系统错误或异常使用 ERROR 级别

### 3. 性能考虑
- 生产环境建议将日志级别调整为 INFO 或更高
- 避免在高频调用的方法中使用 DEBUG 日志
- 大对象序列化前检查日志级别，避免不必要的性能开销

## 监控与运维

### 健康检查集成
通过 Spring Boot Actuator 暴露健康检查端点，结合日志系统进行服务监控：
```yaml
management:
  endpoints:
    web:
      exposure:
        include: "*"
  endpoint:
    health:
      show-details: always
```

### 分布式追踪集成
项目集成了 Apache SkyWalking APM 工具包，支持链路追踪和性能监控，可与日志系统配合使用进行问题定位。