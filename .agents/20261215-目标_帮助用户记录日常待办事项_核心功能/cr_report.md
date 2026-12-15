# Code Review Report

> **Change** 待办事项核心功能-新增待办事项 · **Branch/Commit** task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-121b4347-116e-45da-85ab-62f9f55b1823 / cb3f8a0 · **Date** 2026-12-15 · **Reviewer** AI
>
> **AI**：等级 **P0 / P1 / P2**；G/S 以 checklist 行内定义为准；Bug 模式以 `bug-pattern-checklist.md` 表头为准（Blocker→P0、Major→P1、Info→P2）。已先执行 `scan-all-rules.sh` 并合并 §5。

---

## 1. 审查范围

| 项 | 值 |
|----|-----|
| `.java` 文件数 | 13 |
| 变更行数 | `+1396 / -0`（全量新增） |
| 系分基线 | `.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/design.md` v1.1 |

| 类/接口 | 路径 | 角色 |
|---------|------|------|
| `TodoApplication` | `src/main/java/com/example/todo/TodoApplication.java` | Spring Boot 启动类 |
| `ApiResponse` | `src/main/java/com/example/todo/common/ApiResponse.java` | 统一出参结构 |
| `TodoErrorCode` | `src/main/java/com/example/todo/common/constant/TodoErrorCode.java` | 错误码常量 |
| `BusinessException` | `src/main/java/com/example/todo/common/exception/BusinessException.java` | 业务异常 |
| `GlobalExceptionHandler` | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | 全局异常处理 |
| `TodoController` | `src/main/java/com/example/todo/controller/TodoController.java` | oneapi 控制器 (POST /api/todo) |
| `TodoItemDO` | `src/main/java/com/example/todo/dao/entity/TodoItemDO.java` | 数据对象 |
| `TodoItemMapper` | `src/main/java/com/example/todo/dao/mapper/TodoItemMapper.java` | MyBatis 数据访问 |
| `TodoItemDTO` | `src/main/java/com/example/todo/model/dto/TodoItemDTO.java` | 出参 DTO |
| `CreateTodoRequest` | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | 入参请求对象 |
| `TodoService` | `src/main/java/com/example/todo/service/TodoService.java` | 业务服务接口 |
| `TodoServiceImpl` | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | 业务服务实现 |
| `TodoServiceImplTest` | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | 单元测试 |

---

## 2. 问题计数

| P0 | P1 | P2 |
|----|----|----|
| 0 | 2 | 5 |

> P0 = 阻塞（阻止合并）；P1 = 推荐（合并前应修复）；P2 = 参考（可选改进）

---

## 3. Step 2 — 功能（REQ）

### REQ-F01: 新增待办事项（系分 F01 / W01）

| Scenario | 结果 | Spec证据 | 代码证据 | 说明 |
|----------|------|----------|----------|------|
| R01: 事项名称不能为空 | ✅ | design §5.1.3.1 R01 | `CreateTodoRequest.java:27` `@NotBlank(message="事项名称不能为空")`; `GlobalExceptionHandler.java:100-103` 映射 TODO_001 | 提示语与系分完全一致 |
| R02: 事项名称长度 ≤ 200 字符 | ✅ | design §5.1.3.1 R02 | `CreateTodoRequest.java:28` `@Size(max=200)` | 提示语"事项名称长度不能超过200字符"与 v1.1 系分一致 |
| R03: 事项描述长度 ≤ 2000 字符 | ✅ | design §5.1.3.1 R03 | `CreateTodoRequest.java:32` `@Size(max=2000)` | 提示语与 v1.1 系分一致；description 选填 |
| R04: tenant_id 从当前登录上下文/统一拦截器透传，缺失返回 TODO_003 | ✅ | design §5.1.2 入参表（X-Tenant-Id）+ §5.1.3.1 R04 | `TodoController.java:51` 读取 Header；`TodoServiceImpl.java:43-45` 空白校验 → TODO_003 | 与 v1.1 系分接口契约一致；认证组件未实现属系分假设 A01 |
| 创建成功后返回完整待办事项信息 | ✅ | design §5.1.2 出参表（id/name/description/gmtCreate） | `TodoServiceImpl.java:58,85-97 convertToDTO` | 字段与格式一致 |
| 错误码映射完整 | ✅ | design §5.1.2 错误码表（SUCCESS/TODO_001/002/003/500） | `TodoErrorCode.java:14-35`; `GlobalExceptionHandler.java:36-89` | 5 个错误码全覆盖 |
| API 路径匹配 | ✅ | design §4.1 W01: POST /api/todo | `TodoController.java:23,49` | 路径/方法一致 |
| 表结构与系分一致 | ✅ | design §5.1.1.1 todo_item（6 字段 + 3 索引） | `TodoItemDO.java`; `TodoItemMapper.xml:6-10`; `schema.sql:4-16` | 字段/类型/索引一致 |
| 数据库连接失败返回 TODO_500 | ✅ | design §5.1.3.1 异常场景表 | `GlobalExceptionHandler.java:71-76,84-89` | DataAccessException 统一映射 TODO_500 |

**结论**：F01 功能全覆盖，R01–R04 与错误码映射均与 v1.1 系分一致，无功能 P0。

---

## 4. Step 3 — 可读性检查

| 结果 | 说明 |
|------|------|
| ✅ | A1–A7 全部通过。脚本预扫无 A 类命中；所有文件 UTF-8、无 Tab、K&R 大括号、4 空格缩进、行宽 ≤120、import 分组与排序规范、命名规范（UpperCamelCase/lowerCamelCase/UPPER_SNAKE_CASE）、public 类与方法均含 Javadoc、无通配符 import。 |

---

## 5. Step 4 — 可靠性检查

### 5.1 脚本预扫结果

`scan-all-rules.sh src/main/java src/test/java`：

```text
[P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69

=== Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned ===
```

### 5.2 综合结论

| 域 | 参考 | 结果 | 等级 | 说明 |
|----|------|------|------|------|
| 可靠性 | `reliability-checklist.md` G1–G17 | ⚠️ | P1/P2 | 详见 5.3 |
| 安全 | `security-checklist.md` S1–S10 | ⚠️ | P1/P2 | 详见 5.4 |
| Bug 模式 | `bug-pattern-checklist.md` B/M/I | ⚠️ | P1 | 预扫命中 M016；其余已扫无命中，LLM 复核无新增 |

### 5.3 可靠性明细

| ID | 结果 | 说明 |
|----|------|------|
| G1.1–G1.4 | N/A | 创建为独立 INSERT，无读后写/锁竞争 |
| G2.1 | P2 | 创建接口无幂等键；系分明确不引入幂等设计，内部低并发可接受 |
| G2.2–G2.3 | N/A | 无重试/定时任务/MQ |
| G3.1–G3.2 | N/A | 单库单表 INSERT，无分布式事务 |
| G4.1–G4.3 | N/A | 仅简单 INSERT，无复杂查询 |
| G5.1 | N/A | 无 MQ |
| G6.1–G6.2 | N/A | 无缓存 |
| G7.1–G7.2 | N/A | 无调度任务 |
| G8.1 | ✅ | 异常统一由 `GlobalExceptionHandler` 处理并记录日志 |
| G8.2–G8.6 | N/A | 无外部 RPC / 流 / 线程池 |
| G9.1 | ✅ | DB 异常由 `DataAccessException` 统一捕获并返回 TODO_500 |
| G9.2 | ✅ | HikariCP `connection-timeout: 3000`（`application.yml:16`） |
| G9.3 | N/A | 无重试逻辑 |
| G10.1 | ✅ | `ApiResponse.data` 错误时为 null，语义清晰 |
| G10.2–G10.3 | N/A | 首版接口 |
| G11.1 | ✅ | 5 个测试方法（7 用例），均含断言 |
| G11.2 | P2 | 缺少 Controller 层 `/api/todo` 参数校验与错误码映射切片测试 |
| G11.3 | ✅ | tenantId 空值校验（`TodoServiceImpl.java:43-45`） |
| G11.4 | N/A | 无数值运算 |
| G12.1–G12.2 | N/A | 非资损场景 |
| G13.1 | ✅ | 业务校验 WARN、系统异常 ERROR、成功 INFO |
| **G14.2** | **P1** | **租户 ID 来自用户可控请求头 `X-Tenant-Id`**（`TodoController.java:51`）。v1.1 系分已将该请求头写入接口契约并标注假设 A01（本期未实现登录态校验），实现与设计一致；但安全上应由统一认证拦截器写入登录上下文，当前存在跨租户写入风险 |
| **G14.3** | **P1** | **`LocalDateTime.now()` 未指定时区**（`TodoServiceImpl.java:69`），依赖 JVM 默认时区，与 `application.yml` 的 `serverTimezone=Asia/Shanghai` / Jackson `GMT+8` 可能不一致 |
| G14.4 | ✅ | `DateTimeFormatter` 仅格式化 `LocalDateTime`，无需时区 |
| G15.1–G15.3 | N/A | 全新表与接口，无兼容问题 |
| G16.1 | P2 | 无调用量/成功率/耗时埋点，系分 §7.1 已规划但本期未实现 |
| G16.2 | P2 | `GlobalExceptionHandler.java:61` 参数校验日志仅含 field + message，缺 tenantId 等上下文 |
| G16.3 | ✅ | 日志级别正确 |
| G16.4 | ✅ | 无空 catch / printStackTrace |
| G17.1–G17.3 | P2 | 无功能开关/降级预案，系分 §7.3 已规划但本期未实现 |

### 5.4 安全明细

| ID | 结果 | 说明 |
|----|------|------|
| S1.1 | ✅ | SQL 全部 `#{}` 参数化（`TodoItemMapper.xml:9`），无 `${}` |
| S1.2–S1.3 | N/A | 无动态排序/表名/LIKE/IN |
| S2.1–S2.3 | N/A | 纯 JSON API，无 HTML 渲染 |
| S3.1–S3.3 | N/A | 无外部 URL 请求 |
| S4.1–S4.2 | N/A | 无命令执行 |
| S5.1–S5.2 | N/A | 无 XML 解析 |
| S6.1–S6.3 | N/A | 无自定义反序列化 |
| S7.1–S7.3 | N/A | 无文件上传/下载 |
| S8.1 | P1 | 接口未实现认证（系分假设 A01），租户由请求头透传；与 G14.2 同一问题合并记录 |
| S8.2 | ✅ | 创建使用 POST |
| S8.3 | P2 | 自增 ID 可预测；内部工具非安全敏感场景 |
| S8.4 | N/A | 无 Cookie 操作 |
| S9.1 | ✅ | 数据库账号密码通过环境变量注入（`application.yml:11-12`），无硬编码 |
| S9.2 | ✅ | 日志仅输出 name/tenantId，未记录密码/token 等敏感信息 |
| S9.3–S9.4 | N/A | 内部服务，无传输加密/随机数需求 |
| S10.1–S10.3 | N/A | 无 CSRF/CORS/跳转场景 |

> **验证说明**：当前运行环境缺少 `mvn`（`No such file or directory`），未能执行 `mvn test` 构建验证；本次结论基于预扫脚本与全量静态代码审查。

---

## 6. Step 5 — 自定义扩展检查

| 域 | 参考 | 结果 | 说明 |
|----|------|------|------|
| 自定义扩展 | `customized-checklist.md` | N/A | 自定义规则未启用（仅含示例项 U1.1） |

---

## 7. 结论

- **合并建议**：修复后合并（P0=0，P1=2，P2=5）
- **P0**：无
- **P1**：
  1. `M016` / `G14.3` — `LocalDateTime.now()` 未指定时区：`src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69`
  2. `G14.2` / `S8.1` — 租户 ID 来自用户可控请求头：`src/main/java/com/example/todo/controller/TodoController.java:51`
- **P2**：
  1. `G2.1` — 创建接口无幂等键
  2. `G11.2` — 缺少 Controller 层切片测试
  3. `G16.1` — 无监控埋点
  4. `G16.2` — 参数校验异常日志缺少请求上下文
  5. `G17.1` — 无功能开关
- **一句话**：功能完整覆盖 v1.1 系分全部业务规则与错误码，代码规范良好；两项 P1 为时区一致性隐患与租户透传安全权衡，建议合并前修复时区问题，接入认证后替换租户取值方式。

---

## 7.1 问题片段

- **P1** `M016` / `G14.3` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69` — `LocalDateTime.now()` 未显式指定时区，依赖 JVM 默认时区，跨环境部署时可能存在时间不一致。
  片段范围：`src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:68-77`

```java
L68|    private TodoItemDO buildTodoItemDO(CreateTodoRequest request, String tenantId) {
L69|        LocalDateTime now = LocalDateTime.now();
L70|        TodoItemDO todoItemDO = new TodoItemDO();
L71|        todoItemDO.setTenantId(tenantId);
L72|        todoItemDO.setName(request.getName());
L73|        todoItemDO.setDescription(request.getDescription());
L74|        todoItemDO.setGmtCreate(now);
L75|        todoItemDO.setGmtModified(now);
L76|        return todoItemDO;
L77|    }
```

- **P1** `G14.2` / `S8.1` `src/main/java/com/example/todo/controller/TodoController.java:51` — 租户 ID 从请求头 `X-Tenant-Id` 获取，用户可任意指定，存在跨租户写入风险；系分假设 A01 表明本期未实现登录态校验。
  片段范围：`src/main/java/com/example/todo/controller/TodoController.java:49-57`

```java
L49|    @PostMapping
L50|    public ApiResponse<TodoItemDTO> createTodo(@Valid @RequestBody CreateTodoRequest request,
L51|            @RequestHeader(name = TENANT_ID_HEADER, required = false) String tenantId) {
L52|        if (LOGGER.isInfoEnabled()) {
L53|            LOGGER.info("新增待办事项请求, name:{}, tenantId:{}", request.getName(), tenantId);
L54|        }
L55|        TodoItemDTO todoItemDTO = todoService.createTodo(request, tenantId);
L56|        return ApiResponse.success(todoItemDTO);
L57|    }
```

- **P2** `G16.2` `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:61` — 参数校验异常日志缺少 tenantId 等请求上下文，排障定位信息不足。
  片段范围：`src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:54-63`

```java
L54|    @ExceptionHandler(MethodArgumentNotValidException.class)
L55|    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(
L56|            MethodArgumentNotValidException e) {
L57|        FieldError fieldError = e.getBindingResult().getFieldError();
L58|        String field = fieldError == null ? "" : fieldError.getField();
L59|        String message = fieldError == null ? TodoErrorCode.MSG_PARAM_INVALID : fieldError.getDefaultMessage();
L60|
L61|        LOGGER.warn("请求参数校验失败, field:{}, errorMessage:{}", field, message);
L62|        return ResponseEntity.ok(ApiResponse.error(resolveValidationErrorCode(field), message));
L63|    }
```

> 其余 P2（G2.1 幂等键、G16.1 埋点、G17.1 功能开关）为功能缺失类设计建议，无具体缺陷代码行，不提供代码片段；G11.2 为测试覆盖缺失，对应测试类 `TodoServiceImplTest.java` 无 Controller 测试。

---

## 8. 修复任务列表

### P0

- 无待修复项。

### P1

- [ ] **P1** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69` — 将 `LocalDateTime.now()` 改为显式时区（如 `LocalDateTime.now(ZoneId.of("Asia/Shanghai"))`），与 `application.yml` 时区配置对齐
- [ ] **P1** `src/main/java/com/example/todo/controller/TodoController.java:51` — 接入统一认证拦截器后，将租户 ID 取值从 `@RequestHeader("X-Tenant-Id")` 改为从登录上下文获取并校验归属

### P2

- [ ] **P2** `G2.1` — 评估为创建接口引入幂等键（如客户端生成 requestId），防止网络重试导致重复创建
- [ ] **P2** `G11.2` — 补充 `TodoController` 切片测试（`@WebMvcTest` + MockMvc），覆盖 name/description 边界值与错误码映射
- [ ] **P2** `G16.1` — 接入监控体系，为 POST /api/todo 添加调用量/成功率/耗时埋点
- [ ] **P2** `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:61` — 参数校验日志补充 tenantId 等请求上下文信息
- [ ] **P2** `G17.1` — 为创建接口添加配置中心开关，支持紧急关闭
