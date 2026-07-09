## 错误处理架构概述

CampusBeast微服务工程采用统一的错误处理体系，基于Spring Boot的`@RestControllerAdvice`机制实现全局异常捕获，结合自定义业务异常类和标准化响应封装，确保各微服务间错误处理的一致性。

## 核心组件

### 1. 业务异常类（BusinessException）
位于`beast-common/exception/BusinessException.java`，继承`RuntimeException`，包含错误码和消息字段。提供三种构造方式：仅消息、错误码+消息、带异常链的错误码+消息+原因。

### 2. 全局异常处理器（GlobalExceptionHandler）
位于`beast-common/exception/GlobalExceptionHandler.java`，使用`@RestControllerAdvice`注解实现全局异常拦截，处理以下异常类型：
- `BusinessException`: 业务逻辑异常，返回对应的错误码和消息
- `MethodArgumentNotValidException`: 参数校验失败，收集所有字段错误信息
- `IllegalArgumentException`: 非法参数异常
- `Exception`: 未捕获的系统异常，返回通用错误提示

### 3. 统一响应封装（R<T>）
位于`beast-common/response/R.java`，提供标准化的HTTP响应格式，包含code、message、data和timestamp字段。提供静态工厂方法：
- `success()`: 成功响应
- `error(code, message)`: 业务错误响应
- `unauthorized()/forbidden/notFound/badRequest()`: HTTP状态码对应的错误响应

## 微服务层错误处理

### 网关层降级处理
`beast-gateway/controller/FallbackController.java`提供网关级别的熔断降级，为认证服务、用户服务等关键服务提供默认降级响应，返回503状态码和友好的错误提示。

### Feign客户端降级
每个Feign客户端都有对应的Fallback实现，如`AiFeignClientFallback.java`，在服务不可用时返回标准化的503错误响应，保证调用方的稳定性。

### 业务层异常抛出
各业务微服务的Controller中广泛使用`throw new BusinessException(错误码, 错误消息)`模式，常见场景包括：
- 资源不存在：404错误码
- 权限不足：401/403错误码  
- 业务规则违反：400错误码
- 第三方服务调用失败：根据下游服务返回码处理

## 设计决策与约定

1. **错误码规范**：使用HTTP状态码作为业务错误码，保持RESTful语义一致性
2. **异常传播**：业务异常在Controller层抛出，由全局处理器统一捕获并转换为标准响应
3. **降级策略**：对外部依赖服务采用熔断降级，避免级联故障
4. **日志记录**：所有异常都通过Slf4j记录详细日志，便于问题排查
5. **用户体验**：向客户端返回友好、明确的错误提示信息

## 开发者约定

- 业务异常必须使用`BusinessException`，禁止直接抛出运行时异常
- 错误码应遵循HTTP状态码语义，4xx表示客户端错误，5xx表示服务端错误
- 在Controller层进行业务验证和异常抛出，Service层专注于业务逻辑
- 对第三方服务调用必须进行异常处理和降级处理
- 敏感信息不得出现在错误消息中