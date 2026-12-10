# Code Review Report

> **变更** 待办事项创建功能-编码阶段增量（round 1） · **分支/提交** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-115ee62e-77c8-47f9-b561-c96a01b8fbb4` / `ce10041` · **日期** 2026-12-10 · **审查者** AI
>
> 评审依据：`.agents/20261210-目标_帮助用户记录日常待办事项_核心功能/design.md`（v1.1）；驱动清单：同目录 `2026-12-10-0847-cr-checklist.md`。

---

## 1. 审查范围

| 项 | 值 |
|----|-----|
| 纳入评审的 `.java` 文件数 | 1 |
| 变更行数 | Java `+5 / -1`；本次提交合计 `+22 / -14`（4 个文件） |
| 提交范围 | `git show ce10041`（工作区干净，无未提交改动） |

| 类/接口 | 路径 | 角色 |
|---------|------|------|
| `TodoServiceImpl` | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | 业务服务实现（本次唯一 Java 变更：时间字段显式时区） |

关联参照文件（未在本次提交变更，参与 REQ 验证）：`TodoController.java`、`CreateTodoRequest.java`、`GlobalExceptionHandler.java`、`TodoItemMapper.xml`、`TodoServiceImplTest.java`、`src/test/resources/schema.sql`；非 Java 变更 `docs/ARCHITECTURE.md`、`docs/modules/todo/README.md` 已在需求对账中核对。

**[降级说明]** 当前运行环境无 JDK/Maven（`java`、`mvn` 均不在 PATH，仓库无 `mvnw`），无法执行 `mvn test`。本次以「可编程规则脚本 `scan-all-rules.sh`（52/222 条规则）+ 静态逐分支核对」完成验证；变更本身为单行时区显式化与 DDL 文档/测试脚本默认值对齐，单测断言（`TodoServiceImplTest:96-98` 以写入时同一 `LocalDateTime` 反推格式化结果）不受时区变更影响。

---

## 2. 问题计数

| P0 | P1 | P2 |
|----|----|-----|
| 0 | 1 | 7 |

> P0 = 阻塞（阻止合并）；P1 = 推荐（合并前应修复）；P2 = 参考（可选改进）。

---

## 3. Step 2 — 功能（REQ）

| REQ | Scenario | Result | Spec Evidence | Code Evidence |
|-----|----------|--------|---------------|---------------|
| REQ-01 | 名称 null/空/全空白 → TODO_001，不触达数据库 | ✅ | design §5.2.3.1 R01；§5.2.2 入参表 | `CreateTodoRequest.java:27`；`GlobalExceptionHandler.java:100-103` |
| REQ-02 | 名称 >200 字符 → TODO_001 | ✅ | design R02 | `CreateTodoRequest.java:28` |
| REQ-03 | 描述 >2000 字符 → TODO_002；描述可空 | ✅ | design R03、A07 | `CreateTodoRequest.java:32`；`TodoServiceImpl.java:77` |
| REQ-04 | 租户缺失/空白 → TODO_003，不写库 | ⚠️ | design R04；§6.4.2.1 | `TodoServiceImpl.java:47-49`；`TodoController.java:51`（取值方式见 G14.2，P1） |
| REQ-05 | 影响行数≠1 → TODO_500 + error 日志 | ✅ | design R05 | `TodoServiceImpl.java:53-57` |
| REQ-06 | 成功返回 id/name/description/gmtCreate | ✅ | design R06；§5.2.2 出参表 | `TodoServiceImpl.java:62,89-101` |
| REQ-07 | gmt_create/gmt_modified 同一时刻，应用按 Asia/Shanghai 生成 | ✅ | design R07；§5.1 时区；§6.3 | `TodoServiceImpl.java:33,73,78-79`（本次变更，`LocalDateTime.now(ZONE_ASIA_SHANGHAI)`） |
| REQ-08 | 名称/描述原样存储不 trim | ✅ | design R08、A09 | `TodoServiceImpl.java:76-77` |
| REQ-09 | SQL 预编译，禁止拼接 | ✅ | design R09 | `TodoItemMapper.xml:9`（全 `#{}`） |
| REQ-10 | `tenant_id` NOT NULL 且有默认值 `''`（C02） | ✅ | design C02；§5.2.1.1 | `src/test/resources/schema.sql:7`、`docs/ARCHITECTURE.md:46`、`docs/modules/todo/README.md:78` 三处一致 |
| REQ-11 | 错误码/HTTP 状态码按 §5.1 | ✅ | design §5.1 错误码与状态码约定 | `GlobalExceptionHandler.java:38-45,62,71-76` |
| REQ-12 | POST /api/todo + 统一出参 | ✅ | design §4.1 W01 | `TodoController.java:23,49,57` |

**结论**：F01 的业务规则 R01–R09 与增量变更点 C02 全部有实现或文档证据；REQ-04 为设计已登记的过渡方案（A01/C05/L02），不构成功能缺失，无 P0。

---

## 4. Step 3 — 可读性检查

| Result | Notes |
|------|--------------------------------|
| ✅ | A1–A7 全部通过：UTF-8、K&R 大括号、4 空格缩进、行宽 ≤120、import 分组并按 ASCII 升序、命名规范（`ZONE_ASIA_SHANGHAI` 为 UPPER_SNAKE_CASE）、公有类与方法 Javadoc 齐全、`@Override` 完整、无通配符 import、无 Tab。脚本 A 类规则 0 命中。 |

---

## 5. Step 4 — 可靠性检查

### 5.1 脚本预扫（`references/script/scan-all-rules.sh`）

执行目标：`src/main/java/com/example/todo src/main/resources/mapper src/test/java src/test/resources`

```text
=== Step 4 Rule Scan (B/M/I + A/S/G) ===
Targets: src/main/java/com/example/todo src/main/resources/mapper src/test/java src/test/resources
Engine:  ripgrep


=== No findings. 52/222 rules scanned ===
```

### 5.2 综合结论

| 域 | 参考 | 结果 | 等级 | 说明 |
|----|------|------|------|------|
| 可靠性 | `reliability-checklist.md` G1-G17 | ⚠️ | P1/P2 | 1 项 P1（G14.2）、5 项 P2（G2.1/G11.2/G16.1/G16.2/G17.1） |
| 安全 | `security-checklist.md` S1-S10 | ⚠️ | P1/P2 | 1 项 P1（S8.1，与 G14.2 同源）、2 项 P2（S8.3/S9.2） |
| Bug 模式 | `bug-pattern-checklist.md` B/M/I（118 条） | ✅ | — | 脚本 0 命中；LLM 逐条补充核对无命中，M016（上一轮 P1）已闭环 |

### 5.3 命中与关键项

| ID | 结果 | 等级 | 位置 | 说明 |
|----|------|------|------|------|
| G14.2 / S8.1 | ⚠️ | P1 | `TodoController.java:51` | 租户 ID 取自用户可控请求头 `X-Tenant-Id`，应用内无认证。设计 A01/C05/L02 明确为过渡方案，前提是网关注入并剥离外部同名头；前提未落实前存在越权写入风险 |
| G2.1 | ⚠️ | P2 | `TodoServiceImpl.java:44-63` | 创建接口无幂等键，重复提交产生多条记录；设计 A08 显式接受该语义 |
| G11.2 | ⚠️ | P2 | `TodoServiceImplTest.java` | 缺 Controller 层 `@WebMvcTest` 切片测试，参数边界与错误码映射无接口级回归 |
| G16.1 | ⚠️ | P2 | `TodoController.java:49-58` | 无调用量/成功率/耗时埋点（设计 §7.1 规划，以日志替代） |
| G16.2 | ⚠️ | P2 | `GlobalExceptionHandler.java:61` | 参数校验失败日志仅含 field/message，缺 tenantId 等上下文 |
| G17.1 | ⚠️ | P2 | `TodoController.java:49-58` | 无应用内急停开关；设计 A10 显式不引入，网关摘流兜底 |
| S8.3 | ⚠️ | P2 | `TodoServiceImpl.java:95,98-101` | 自增主键对外可预测；内部工具非敏感场景，设计已选型 |
| S9.2 | ⚠️ | P2 | `CreateTodoRequest.java:51-54` | `toString()` 含 description 全文，当前未打印；后续整体打印入参将导致自由文本落盘，违反设计「日志禁止打印描述全文」 |
| M016 / G14.3 | ✅ | — | `TodoServiceImpl.java:33,73` | **本轮修复确认**：`LocalDateTime.now(ZONE_ASIA_SHANGHAI)`，不再依赖 JVM 默认时区，与 `application.yml` `serverTimezone=Asia/Shanghai` 一致；两个时间字段共用同一 `now`，满足 R07 |
| G15.1 | ✅ | — | `docs/ARCHITECTURE.md:46`、`src/test/resources/schema.sql:7` | 新增表且 `tenant_id` 带 `DEFAULT ''`，向后兼容，无删列/改类型 |

> 其余 G/S 项逐条结论见驱动清单 `2026-12-10-0847-cr-checklist.md` §4.2、§4.3（全部已勾选，N/A 均附原因）。

---

## 6. Step 5 — 自定义扩展检查

| 域 | 参考 | 结果 | 说明 |
|----|------|------|------|
| 自定义扩展 | `customized-checklist.md` U* | N/A | `N/A (custom rules not enabled)`：清单仅含示例项，无项目级自定义规则；附带核对 `TodoController.java:50` 已使用 `@Valid`。 |

---

## 7. 结论

- **合并建议**：通过（无 P0；1 项 P1 为设计已登记的过渡方案，需网关配置保障，不阻塞本期合并）
- **P0**：无
- **P1**：1. G14.2 / S8.1 — 租户 ID 来自用户可控请求头 `TodoController.java:51`
- **P2**：1. G2.1 无幂等键；2. G11.2 缺 Controller 切片测试；3. G16.1 无监控埋点；4. G16.2 校验异常日志缺上下文；5. G17.1 无急停开关；6. S8.3 自增 ID 可预测；7. S9.2 `CreateTodoRequest.toString()` 含描述全文
- **一句话**：本轮变更正确收敛了上一轮 P1 时区问题并对齐了 C02 表结构默认值，功能与系分一致、无阻塞缺陷；残余风险集中在「认证/租户透传」这一已留痕的过渡设计上。

---

## 7.1 问题片段

- **P1** `G14.2` / `S8.1` `src/main/java/com/example/todo/controller/TodoController.java:51` — 租户标识取自用户可控请求头，应用内未校验登录态，需网关剥离外部同名头后才能成立。

  片段范围：`src/main/java/com/example/todo/controller/TodoController.java:49-58`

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

- **P2** `G2.1` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:44-63` — 写接口无幂等键；设计 A08 已接受「重复记录」语义，此处仅登记风险。

  片段范围：`src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:44-63`

```java
L44|    @Override
L45|    public TodoItemDTO createTodo(CreateTodoRequest request, String tenantId) {
L46|        // 业务规则 R04：租户 ID 必须来自登录上下文
L47|        if (!StringUtils.hasText(tenantId)) {
L48|            throw new BusinessException(TodoErrorCode.TENANT_INFO_MISSING, TodoErrorCode.MSG_TENANT_INFO_MISSING);
L49|        }
L50|
L51|        // 组装待办事项数据对象并持久化
L52|        TodoItemDO todoItemDO = buildTodoItemDO(request, tenantId);
L53|        int affectedRows = todoItemMapper.saveTodoItem(todoItemDO);
```

- **P2** `G11.2` `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java:35-63` — 仅 Service 层单测，缺 Controller 切片测试，`@Valid` 边界与错误码映射无接口级回归。

  片段范围：`src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java:35-63`

```java
L35|@ExtendWith(MockitoExtension.class)
L36|class TodoServiceImplTest {
L37|
L38|    /** 测试租户 ID */
L39|    private static final String TENANT_ID = "tenant_0001";
L40|
L41|    /** 测试事项名称 */
L42|    private static final String NAME = "完成系分设计文档";
...
L59|    @Mock
L60|    private TodoItemMapper todoItemMapper;
L61|
L62|    @InjectMocks
L63|    private TodoServiceImpl todoService;
```

- **P2** `G16.1` `src/main/java/com/example/todo/controller/TodoController.java:49-58` — 创建接口无调用量/成功率/耗时埋点，仅有 INFO 日志，无法直接量化 P99。

  片段范围：`src/main/java/com/example/todo/controller/TodoController.java:49-58`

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

- **P2** `G16.2` `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:61` — 参数校验失败日志缺少 tenantId/请求路径，排障时无法定位调用方。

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

- **P2** `G17.1` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:52-57` — 创建链路无应用内开关，故障时只能依赖网关摘流/回滚。

  片段范围：`src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:51-57`

```java
L51|        // 组装待办事项数据对象并持久化
L52|        TodoItemDO todoItemDO = buildTodoItemDO(request, tenantId);
L53|        int affectedRows = todoItemMapper.saveTodoItem(todoItemDO);
L54|        if (AFFECTED_ROWS_SUCCESS != affectedRows) {
L55|            LOGGER.error("新增待办事项失败, affectedRows:{}, tenantId:{}", affectedRows, tenantId);
L56|            throw new BusinessException(TodoErrorCode.SYSTEM_ERROR, TodoErrorCode.MSG_SYSTEM_ERROR);
L57|        }
```

- **P2** `S8.3` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:95,98-101` — 对外返回可预测的连续自增 ID；内部工具场景可接受，但为后续接口越权遍历留下可枚举面。

  片段范围：`src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:94-101`

```java
L94|        TodoItemDTO todoItemDTO = new TodoItemDTO();
L95|        todoItemDTO.setId(todoItemDO.getId());
L96|        todoItemDTO.setName(todoItemDO.getName());
L97|        todoItemDTO.setDescription(todoItemDO.getDescription());
L98|        todoItemDTO.setGmtCreate(todoItemDO.getGmtCreate() == null
L99|                ? null : DATE_TIME_FORMATTER.format(todoItemDO.getGmtCreate()));
L100|        return todoItemDTO;
L101|    }
```

- **P2** `S9.2` `src/main/java/com/example/todo/model/request/CreateTodoRequest.java:51-54` — `toString()` 输出 description 全文，与设计「日志禁止打印事项描述全文」冲突，属潜在泄露点。

  片段范围：`src/main/java/com/example/todo/model/request/CreateTodoRequest.java:51-54`

```java
L51|    @Override
L52|    public String toString() {
L53|        return "CreateTodoRequest{name='" + name + "', description='" + description + "'}";
L54|    }
```

---

## 8. 修复任务列表

### P0

- 无待修复项。

### P1

- [ ] **P1** `src/main/java/com/example/todo/controller/TodoController.java:51` — 接入统一认证后，将租户 ID 由 `X-Tenant-Id` 请求头改为从登录上下文（`SecurityContext`/ThreadLocal）获取，并在部署基线中固化「网关剥离外部同名请求头」要求

### P2 (Optional)

- [ ] **P2** `G2.1` — 评估为创建接口引入客户端幂等键（如 `requestId` + 唯一约束），防止网络重试产生重复记录
- [ ] **P2** `G11.2` — 补充 `TodoController` `@WebMvcTest` + MockMvc 切片测试，覆盖 name/description 边界值与 TODO_001/TODO_002/TODO_003 映射
- [ ] **P2** `G16.1` — 为 `POST /api/todo` 增加调用量/成功率/耗时埋点（或接入网关访问日志统计）
- [ ] **P2** `G16.2` — 在 `GlobalExceptionHandler.java:61` 参数校验失败日志中补充 tenantId、请求路径等可定位上下文
- [ ] **P2** `G17.1` — 为创建接口补充配置中心开关，支持不发布急停
- [ ] **P2** `S8.3` — 评估对外 ID 的可枚举风险，后续查询接口强制携带 `tenant_id` 条件，避免按主键直查
- [ ] **P2** `S9.2` — 移除 `CreateTodoRequest.toString()` 中的 description 明文，或改为脱敏输出
