本仓库采用 Spring Boot 默认集成的 SLF4J + Logback 作为日志框架，通过 Lombok 的 `@Slf4j` 注解在各模块 Service/Controller 中注入 `log` 实例进行输出。整体为最简配置，未引入独立日志组件或自定义 Appender。

**核心实现与约定**
- 日志门面：统一使用 `lombok.extern.slf4j.Slf4j`，类上标注 `@Slf4j` 后直接调用 `log.info/warn/error/debug`。
- 全局异常集中记录：`beast-common` 中的 `GlobalExceptionHandler` 对业务异常、参数校验异常、非法参数及兜底系统异常均通过 `log.error` 输出，并附带错误码/消息/堆栈。
- 关键业务事件打点：各微服务在重要状态变更处插入 `log.info`，如任务完成（`TaskServiceImpl`）、神兽进化（`BeastServiceImpl`），并以 key=value 形式携带上下文字段（studentId、taskId、beastId 等）便于检索。
- 外部调用失败告警：AI 服务在 LLM 请求失败时以 `log.error` 记录异常信息（`AiServiceImpl`）。

**日志级别策略**
- 生产默认根级别未在代码中显式设置，由各模块 `application.yml` 覆盖；目前所有服务均在各自 `application.yml` 中将 `com.campusbeast` 包设为 `DEBUG`，便于开发调试。
- 异常路径统一走 `error`，业务过程性记录走 `info`，未发现 `warn/debug` 的广泛使用。

**结构化字段**
- 日志格式遵循 Spring Boot 默认 PatternLayout（含时间戳、线程、级别、logger 名、消息），未自定义 `%X/MDC` 链路追踪字段，也未将 traceId/correlationId 注入到日志上下文中。
- 业务关键字段以模板字符串拼接方式嵌入消息体（如 `"任务完成: studentTaskId={}, taskId={}, studentId={}"`），属于半结构化文本而非 JSON 对象。

**配置位置**
- 每个微服务模块的 `src/main/resources/application.yml` 内均有独立的 `logging.level.com.campusbeast=DEBUG` 片段，未见统一的 `logback-spring.xml` 或 Nacos 远程日志配置。

**开发者应遵循的规则**
1. 需要打印日志的类直接使用 `@Slf4j` 注解，不要自行声明 Logger 实例。
2. 异常一律用 `log.error`，并在消息中带上可定位的关键 ID（用户/任务/神兽等）。
3. 关键业务流程节点使用 `log.info` 记录，避免在循环或高频路径中使用 `debug`。
4. 如需调整输出级别，修改对应模块 `application.yml` 中 `logging.level.com.campusbeast` 即可。
5. 当前未启用 MDC/traceId，跨服务链路排查需依赖业务 ID 关联日志。