## 错误处理架构概述

CampusBeast 项目采用基于 Spring Boot 的统一错误处理方案，通过自定义业务异常类、全局异常处理器和统一的响应封装对象，实现了跨微服务的标准化错误处理机制。

## 核心组件

### 1. 业务异常定义
**BusinessException** 是项目的核心业务异常类，继承自 `RuntimeException`，包含错误码和业务消息：
- 支持无参构造（默认500错误码）
- 支持带错误码和消息的构造
- 支持带原始异常的构造，便于异常链追踪

### 2. 全局异常处理器
**GlobalExceptionHandler** 使用 `@RestControllerAdvice` 实现集中式异常处理：
- **业务异常处理**：将 BusinessException 转换为标准响应格式，并根据错误码映射HTTP状态码
- **参数校验异常**：处理 `MethodArgumentNotValidException`，聚合所有字段验证错误信息
- **非法参数异常**：处理 `IllegalArgumentException` 等运行时异常
- **系统异常兜底**：捕获所有未处理的 Exception，返回友好的错误提示

### 3. 统一响应封装
**R<T>** 提供标准化的响应格式，包含：
- code: 业务状态码（200成功，4xx客户端错误，5xx服务端错误）
- message: 响应消息
- data: 业务数据
- timestamp: 响应时间戳

提供丰富的静态工厂方法：`success()`、`error()`、`unauthorized()`、`forbidden()`、`notFound()`、`badRequest()` 等。

## 错误码规范

### HTTP状态码映射
- 400 → BAD_REQUEST（参数错误）
- 401 → UNAUTHORIZED（未认证）
- 403 → FORBIDDEN（权限不足）
- 404 → NOT_FOUND（资源不存在）
- 500+ → OK（其他业务错误，保持HTTP 200）

### 业务错误码约定
- 200: 成功
- 400: 请求参数错误
- 401: 认证失败
- 403: 权限不足
- 404: 资源不存在
- 500: 服务器内部错误
- 503: 服务暂时不可用

## 分布式错误处理

### Feign客户端降级
在 **beast-api** 模块中为每个Feign客户端定义了Fallback实现：
- 当远程服务调用失败时，返回预设的错误响应
- 使用 `@FeignClient(name = "service-name", fallback = XxxFallback.class)` 配置
- 降级响应遵循统一的 R<T> 格式

### 网关层容错
**FallbackController** 提供网关级别的降级处理：
- 针对特定服务的独立降级接口
- 返回标准的错误响应格式
- 支持通用默认降级逻辑

## 使用模式

### 业务层异常抛出
```java
// 资源不存在
throw new BusinessException(404, "用户不存在");

// 参数验证失败
throw new BusinessException(400, "用户名或密码错误");

// 权限不足
throw new BusinessException(403, "没有操作权限");
```

### 响应封装
```java
// 成功响应
return R.success(data);
return R.success("操作成功", data);

// 错误响应
return R.error(404, "资源不存在");
return R.unauthorized("请先登录");
```

## 设计优势

1. **统一性**：所有微服务共享相同的错误处理机制
2. **可维护性**：错误处理逻辑集中在公共模块
3. **可扩展性**：易于添加新的异常类型和处理逻辑
4. **用户体验**：提供友好的错误提示信息
5. **调试友好**：详细的日志记录和异常堆栈跟踪
6. **分布式友好**：支持跨服务调用的错误传播和降级

## 开发规范

1. 业务异常必须使用 `BusinessException`，禁止直接抛出 RuntimeException
2. 错误码应遵循HTTP状态码语义
3. 错误消息应简洁明了，面向用户可读
4. 敏感信息不应出现在错误消息中
5. 重要异常应记录详细日志，包含上下文信息