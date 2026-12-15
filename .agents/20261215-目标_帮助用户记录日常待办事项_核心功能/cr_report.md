# Code Review Report

> **Change** 待办事项核心功能-新增待办事项（20261215） · **Branch/Commit** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-e2da8e94-ccc8-4498-aeb7-5463c4e4fc95` / `fb725da`（实现文件来自 `7b93c07`） · **Date** 2026-12-15 · **Reviewer** AI
>
> **AI**: Severity **P0 / P1 / P2**; G/S per checklist row definition; Bug patterns per `bug-pattern-checklist.md` header (Blocker->P0, Major->P1, Info->P2). 已先执行 `scan-all-rules.sh` 并合并至 §5，随后以 LLM 完成脚本未覆盖项。

---

## 1. Review Scope

| Item | Value |
|----|-----|
| `.java` file count | `13` |
| Changed lines | `+866 / -0`（`7b93c07` 新增全部 Java 文件；本轮 `fb725da`/`2d9c73b` 仅新增 design.md / impl.md） |

| Class/Interface | Path | Role (optional) |
|---------|------|--------------|
| `TodoApplication` | `src/main/java/com/example/todo/TodoApplication.java` | Spring Boot 启动类 |
| `ApiResponse` | `src/main/java/com/example/todo/common/ApiResponse.java` | 统一出参结构 |
| `TodoErrorCode` | `src/main/java/com/example/todo/common/constant/TodoErrorCode.java` | 错误码常量 |
| `BusinessException` | `src/main/java/com/example/todo/common/exception/BusinessException.java` | 业务异常 |
| `GlobalExceptionHandler` | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | 全局异常处理 |
| `TodoController` | `src/main/java/com/example/todo/controller/TodoController.java` | REST 控制器 `POST /api/todo` |
| `TodoItemDO` | `src/main/java/com/example/todo/dao/entity/TodoItemDO.java` | 数据对象（`todo_item`） |
| `TodoItemMapper` | `src/main/java/com/example/todo/dao/mapper/TodoItemMapper.java` | MyBatis Mapper |
| `TodoItemDTO` | `src/main/java/com/example/todo/model/dto/TodoItemDTO.java` | 出参 DTO |
| `CreateTodoRequest` | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | 入参请求对象 |
| `TodoService` | `src/main/java/com/example/todo/service/TodoService.java` | 业务服务接口 |
| `TodoServiceImpl` | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | 业务服务实现 |
| `TodoServiceImplTest` | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | Service 单元测试 |

> **动态验证说明（降级）**：环境中无 `mvn` / `gradle` / `./mvnw`，且无本地 `~/.m2` 依赖缓存，无法执行编译与单元测试；按降级协议改为静态代码审查，逐项核对签名、注解、MyBatis 映射、断言与 Mock 行为。上轮 `impl.md` 亦记录了同样受限。本报告未做视觉验证（不涉及图像产物）。

---

## 2. Issue Count

| P0 | P1 | P2 |
|----|----|-----|
| 0 | 2 | 7 |

---

## 3. Step 2 — Functionality (REQ)

### REQ-F01: 新增待办事项（design §5.1 F01 / W01）

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| Given 合法 name/description 与租户头，When `POST /api/todo`，Then 返回 SUCCESS + 完整 DTO（id/name/description/gmtCreate） | ✅ | design §5.1.2 出参表、R04 | `TodoController.java:49-58`；`TodoServiceImpl.java:41-59,85-97`；`TodoServiceImplTest.java:70-99` | 出参时间格式 `yyyy-MM-dd HH:mm:ss`（`TodoServiceImpl.java:29,94-95`） |
| R01：name 为空空白或 >200 → TODO_001，HTTP 200 | ✅ | design §5.1.2 错误码表、§5.1.3 R01 | `CreateTodoRequest.java:27-28`；`GlobalExceptionHandler.java:100-104` | 校验文案与系分响应示例一致 |
| R02：description >2000 → TODO_002，HTTP 200 | ✅ | design §5.1.2 错误码表、R02 | `CreateTodoRequest.java:32`；`GlobalExceptionHandler.java:100-104` | 描述选填，为 null 时不触发校验 |
| R03：`X-Tenant-Id` 缺失/空白 → TODO_003，HTTP 200 | ✅ | design §5.1.2 请求头表、R03 | `TodoController.java:50-51`；`TodoServiceImpl.java:43-45`；`TodoServiceImplTest.java:127-139` | 缺失时在写入前拦截（verify never save） |
| R04：插入受影响行数 != 1 → TODO_500，HTTP 500 | ✅ | design §5.1.3 R04、异常场景表 | `TodoServiceImpl.java:49-53`；`GlobalExceptionHandler.java:38-42`；`TodoServiceImplTest.java:144-154` | 失败时记录 error 日志 |
| 异常分派：`DataAccessException`/未预期异常 → TODO_500（HTTP 500）；业务校验异常 HTTP 200 | ✅ | design §5.1.2 HTTP 状态码约定、§5.1.3 异常场景表 | `GlobalExceptionHandler.java:36-89` | 与 design §5 全局约定一致 |
| 接口路径与方法：`POST /api/todo` | ✅ | design §4.1 W01 | `TodoController.java:22-23,49` | — |
| 持久化：INSERT `todo_item`，回填自增主键，全部 `#{}` | ✅ | design §4.3 S02、§5.1.1.1 | `TodoItemMapper.xml:6-10`；`TodoItemDO.java:13-29` | `useGeneratedKeys="true" keyProperty="id"` |
| 表结构：6 字段 + 索引 `tenant_id`/`gmt_create` | ✅ | design §5.1.1.1 | `src/test/resources/schema.sql:4-16`；`docs/ARCHITECTURE.md:42-55` | 测试库与文档 DDL 字段/类型一致 |

**结论**：F01 功能与业务规则 R01–R04 全部覆盖，错误码与 HTTP 状态码与系分一致，无功能不符合项（P0 = 0）。

---

## 4. Step 3 — Readability Check

> No Java: N/A。

| Result | Notes (write Ax.x and `path:line` for violations) |
|------|--------------------------------|
| ⚠️ | A1–A4、A6、A7 ✅：UTF-8、无 Tab、K&R 括号、4 空格缩进、行宽 ≤120、import 分组有序、命名规范、public 成员 Javadoc 齐全。<br>**A5 P2**：`CreateTodoRequest.java:18` 定义常量 `FIELD_DESCRIPTION = "description"`，全仓库无引用（死代码）。`GlobalExceptionHandler.resolveValidationErrorCode` 采用「非 name 即描述」的兜底分支，该常量未被消费。 |

---

## 5. Step 4 — Reliability Check

**脚本预扫输出**（`bash references/script/scan-all-rules.sh src/main/java src/test/java`，覆盖 52/222 规则）：

```text
=== Step 4 Rule Scan (B/M/I + A/S/G) ===
Targets: src/main/java src/test/java
Engine:  ripgrep

[P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69

=== Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned ===
```

| Domain | Reference | Result | Severity | Notes (list hit IDs or "scanned, no hits") |
|----|------|------|------|-------------------------------------|
| Reliability | `reliability-checklist.md` G1-G17 | ⚠️ | P1/P2 | G14.2（P1，`TodoController.java:51`）、G14.3（P1，`TodoServiceImpl.java:69`）、G11.2（P2）、G16.1（P2）、G16.2（P2，`GlobalExceptionHandler.java:61`）、G17.1（P2）；其余 G 项 N/A 或扫描无命中（G2.1 经系分 §5.1.3 明确无需幂等键，记 N/A） |
| Security | `security-checklist.md` S1-S10 | ⚠️ | P2 | S1.1 ✅（全部 `#{}`）；S9.1 ✅（凭证环境变量注入）；S9.2 ✅（日志无敏感信息）；S8.1（P2，无登录态校验，依赖系分假设 A01 外部认证）、S8.3（P2，自增 ID 可预测）；其余 N/A |
| Bug Pattern | `bug-pattern-checklist.md` B/M/I (120) | ⚠️ | P1 | 预扫命中 M016（`TodoServiceImpl.java:69`）；LLM 逐项复核其余 119 条无命中；B022/B049/B050/B052 日期格式 ✅，B055/B079/B080 测试用法 ✅，I001 异常断言细节 ✅ |

**问题摘要（P1）**：

1. **G14.3 / M016（P1）** — `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69`：`LocalDateTime.now()` 依赖 JVM 默认时区。`application.yml:10` 配置 `serverTimezone=Asia/Shanghai`、`spring.jackson.time-zone: GMT+8`，若部署实例 JVM 时区不同（如 UTC 容器），写库的 `gmt_create/gmt_modified` 与展示口径会产生时区偏差。
2. **G14.2（P1）** — `src/main/java/com/example/todo/controller/TodoController.java:51`：租户 ID 直接取自用户可控请求头 `X-Tenant-Id`，系分 §6.4.2.1 要求来自登录上下文。本期因假设 A01「复用现有内部认证体系，本期不实现」以请求头占位，内部用户低并发场景风险可控，但客户端可伪造任意租户写入，接入认证后必须改为从登录/SecurityContext 取值。

**问题摘要（P2）**：G11.2（缺少 Controller `@WebMvcTest` 与 DAO H2 测试，`src/test/resources/schema.sql`、`application-test.yml` 已配置但未被任何测试引用，与 `docs/ARCHITECTURE.md:67-72` 测试策略不符）、G16.1（无调用量/成功率/耗时埋点）、G16.2（参数校验失败日志缺 tenantId 上下文）、G17.1（无应急开关）、S8.1（无内置认证）、S8.3（自增 ID 可预测）、A5（未使用常量 `FIELD_DESCRIPTION`）。

---

## 6. Step 5 — Custom Extension Check

| Domain | Reference | Result | Severity | Notes (list hit IDs or "custom rules not enabled") |
|----|------|------|------|------------------------------------------|
| Custom Extension | `customized-checklist.md` U* | N/A | — | N/A (custom rules not enabled)：`customized-checklist.md` 仅含示例项 U1.1，无项目级自定义规则 |

---

## 7. Conclusion

- **Merge Recommendation**: Pass / Merge after fix（无 P0，2 项 P1 建议合并前修复；本轮代码未变更，问题与 2026-10-14 评审一致）
- **P0**: 无
- **P1/P2**:
  1. P1 — `TodoServiceImpl.java:69` `LocalDateTime.now()` 未指定时区（M016 / G14.3）
  2. P1 — `TodoController.java:51` 租户 ID 来自用户可控请求头（G14.2）
  3. P2 — G11.2 缺少 Web/DAO 层测试；G16.1 无监控埋点；G16.2 校验失败日志缺上下文；G17.1 无应急开关；S8.1 无认证；S8.3 自增 ID 可预测；A5 死常量 `FIELD_DESCRIPTION`
- **One-liner**: 功能与系分 F01/W01 完全对齐、错误码与异常处理闭环完整、代码规范良好；剩余风险为时区一致性与占位式租户透传两项 P1，以及测试覆盖与可运维性 P2 改进项。

---

## 7.1 Issue Snippets (Required)

- **P1** `G14.3` / `M016` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69` — `LocalDateTime.now()` 未显式指定时区，写入时间受部署环境默认时区影响，与 `application.yml` 中 `serverTimezone=Asia/Shanghai`/`time-zone: GMT+8` 可能不一致。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:66-77`

```java
L66|     * @return 待办事项数据对象
L67|     */
L68|    private TodoItemDO buildTodoItemDO(CreateTodoRequest request, String tenantId) {
L69|        LocalDateTime now = LocalDateTime.now(); // Issue: depends on JVM default timezone
L70|        TodoItemDO todoItemDO = new TodoItemDO();
L71|        todoItemDO.setTenantId(tenantId);
L72|        todoItemDO.setName(request.getName());
L73|        todoItemDO.setDescription(request.getDescription());
L74|        todoItemDO.setGmtCreate(now);
L75|        todoItemDO.setGmtModified(now);
L76|        return todoItemDO;
L77|    }
```

- **P1** `G14.2` `src/main/java/com/example/todo/controller/TodoController.java:51` — 租户 ID 取自用户可控请求头 `X-Tenant-Id`，缺少认证绑定，客户端可伪造任意租户写入；系分 §6.4.2.1 要求来自登录上下文（系分假设 A01 本期不实现认证）。
  Snippet range: `src/main/java/com/example/todo/controller/TodoController.java:49-58`

```java
L49|    @PostMapping
L50|    public ApiResponse<TodoItemDTO> createTodo(@Valid @RequestBody CreateTodoRequest request,
L51|            @RequestHeader(name = TENANT_ID_HEADER, required = false) String tenantId) {
L52|        if (LOGGER.isInfoEnabled()) {
L53|            LOGGER.info("新增待办事项请求, name:{}, tenantId:{}", request.getName(), tenantId);
L54|        }
L55|
L56|        TodoItemDTO todoItemDTO = todoService.createTodo(request, tenantId);
L57|        return ApiResponse.success(todoItemDTO);
L58|    }
```

- **P2** `G16.2` `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:61` — 参数校验失败日志仅含 field/message，缺少 tenantId 等请求上下文，线上排障定位困难。
  Snippet range: `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:54-63`

```java
L54|    @ExceptionHandler(MethodArgumentNotValidException.class)
L55|    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(
L56|            MethodArgumentNotValidException e) {
L57|        FieldError fieldError = e.getBindingResult().getFieldError();
L58|        String field = fieldError == null ? "" : fieldError.getField();
L59|        String message = fieldError == null ? TodoErrorCode.MSG_PARAM_INVALID : fieldError.getDefaultMessage();
L60|
L61|        LOGGER.warn("请求参数校验失败, field:{}, errorMessage:{}", field, message); // Issue: no request context
L62|        return ResponseEntity.ok(ApiResponse.error(resolveValidationErrorCode(field), message));
L63|    }
```

- **P2** `A5` `src/main/java/com/example/todo/model/request/CreateTodoRequest.java:18` — 常量 `FIELD_DESCRIPTION` 全仓库无引用，属于死代码。
  Snippet range: `src/main/java/com/example/todo/model/request/CreateTodoRequest.java:14-24`

```java
L14|    /** 字段名：事项名称，用于校验失败时映射错误码 */
L15|    public static final String FIELD_NAME = "name";
L16|
L17|    /** 字段名：事项描述，用于校验失败时映射错误码 */
L18|    public static final String FIELD_DESCRIPTION = "description"; // Issue: declared but never used
L19|
L20|    /** 事项名称最大长度 */
L21|    private static final int MAX_NAME_LENGTH = 200;
L22|
L23|    /** 事项描述最大长度 */
L24|    private static final int MAX_DESCRIPTION_LENGTH = 2000;
```

- **P2** `G11.2` `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` — 缺少 Controller `@WebMvcTest` 切片测试与 DAO H2 集成测试；`src/test/resources/application-test.yml` 与 `schema.sql` 已配置但无任何测试引用（`docs/ARCHITECTURE.md:67-72` 测试策略要求）。Snippet: `N/A (non-Java：测试能力缺失，无对应代码行)`。

- **P2** `G16.1` `src/main/java/com/example/todo/controller/TodoController.java` — 无调用量/成功率/耗时指标埋点（系分 §7.1 规划未实现）。Snippet: `N/A (non-Java：监控能力缺失)`。

- **P2** `G17.1` `src/main/java/com/example/todo/controller/TodoController.java` — 无配置开关支持紧急关闭（系分 §7.3 规划未实现）。Snippet: `N/A (non-Java：开关能力缺失)`。

- **P2** `S8.1` `src/main/java/com/example/todo/controller/TodoController.java` — 接口无登录态校验，依赖系分假设 A01 的外部统一认证拦截器（本期未实现）。Snippet: `N/A (non-Java：认证能力缺失)`。

- **P2** `S8.3` `src/main/java/com/example/todo/model/dto/TodoItemDTO.java:12` — 返回自增 ID 可预测，非安全敏感内部场景，建议后续如需对外暴露时改为不可枚举标识。Snippet: `N/A (non-Java：接口契约层面)`。

---

## 8. Fix Task List

### P0

- No items to fix.

### P1

- [ ] **P1** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69` — 将 `LocalDateTime.now()` 改为显式时区（如 `LocalDateTime.now(ZoneId.of("Asia/Shanghai"))`）或 `Instant.now()` + UTC 存储，与 `application.yml` 时区配置对齐
- [ ] **P1** `src/main/java/com/example/todo/controller/TodoController.java:51` — 接入统一认证拦截器后，将租户 ID 取值从 `@RequestHeader("X-Tenant-Id")` 改为从登录上下文/SecurityContext 获取

### P2 (Optional)

- [ ] **P2** `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:61` — 参数校验失败日志补充 tenantId 等请求上下文信息
- [ ] **P2** `src/main/java/com/example/todo/model/request/CreateTodoRequest.java:18` — 删除未被引用的常量 `FIELD_DESCRIPTION`，或在 `resolveValidationErrorCode` 中显式使用
- [ ] **P2** `G11.2` — 补充 `TodoController` 的 `@WebMvcTest` 切片测试（校验 name/description 边界值与错误码映射）与 Mapper H2 集成测试，使 `application-test.yml`/`schema.sql` 生效
- [ ] **P2** `G16.1` — 为 `POST /api/todo` 接入调用量/成功率/耗时指标埋点
- [ ] **P2** `G17.1` — 为创建接口增加配置中心应急开关
- [ ] **P2** `S8.1` — 接入统一认证拦截器并补充 `/api/todo` 非白名单配置
- [ ] **P2** `S8.3` — 如需对外暴露，将自增 ID 替换为不可枚举标识
