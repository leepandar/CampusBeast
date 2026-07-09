本仓库采用「自定义业务异常 + 全局异常处理器 + 统一响应体」的三层架构实现跨微服务的错误处理，所有业务服务均复用 beast-common 模块中的公共能力。

## 1. 核心组件
- **BusinessException**（beast-common/.../exception/BusinessException.java）：继承 RuntimeException，携带 code 与 message，提供无参、带码、带 cause 三种构造器，默认 code=500。
- **GlobalExceptionHandler**（beast-common/.../exception/GlobalExceptionHandler.java）：使用 @RestControllerAdvice 集中捕获四类异常：
  - BusinessException → 原样返回 code/message；
  - MethodArgumentNotValidException → 拼接字段校验错误信息，HTTP 400；
  - IllegalArgumentException → HTTP 400；
  - 兜底 Exception → HTTP 500，返回固定提示“系统内部错误，请稍后重试”。
- **R<T>**（beast-common/.../response/R.java）：统一响应结构，包含 code、message、data、timestamp，并提供 success/error/unauthorized/forbidden/notFound/badRequest 等静态工厂方法。

## 2. 调用链上的错误传播
- **Controller 层**：各业务 Controller 在参数校验失败或资源不存在时直接 throw new BusinessException(code, message)，例如用户不存在抛 404、鉴权失败抛 401。
- **Feign 远程调用降级**：每个 Feign Client 配套一个 *Fallback 类（如 AiFeignClientFallback），在服务不可用时返回 R.error(503, "...")，避免调用方崩溃。
- **网关层**：未定义独立的网关级异常处理器，请求进入具体微服务后由该服务的 GlobalExceptionHandler 统一接管。

## 3. 设计约定与约束
- 禁止吞异常：Service/Controller 中捕获异常后应转换为 BusinessException 抛出，不得静默忽略。
- 业务码规范：4xx 表示客户端/鉴权问题（400 参数错、401 未认证、403 无权限、404 资源缺失）；5xx 表示服务端错误（500 通用、503 下游不可用）。
- 不直接抛 RuntimeException：除框架内置异常外，业务异常一律通过 BusinessException 表达，便于全局统一处理。
- 响应体唯一出口：所有接口返回值必须为 R<T>，禁止直接返回 String/Map 裸对象。
- 日志记录：全局异常处理器已对各类异常执行 log.error，业务代码无需重复打印堆栈。

## 4. 关键文件清单
- beast-common/src/main/java/com/campusbeast/common/exception/BusinessException.java
- beast-common/src/main/java/com/campusbeast/common/exception/GlobalExceptionHandler.java
- beast-common/src/main/java/com/campusbeast/common/response/R.java
- beast-common/src/main/java/com/campusbeast/common/feign/AiFeignClientFallback.java（其余 Fallback 模式相同）