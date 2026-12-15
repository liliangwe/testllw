# Code Review Report

> **Change** `todo-create`（待办事项模块：新增待办事项 F01） . **Branch/Commit** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-0789cde1-b8d1-44df-b9b9-411b2f868f0d` / `35112f7` . **Date** `2026-12-15` . **Reviewer** AI
>
> **AI**: Severity **P0 / P1 / P2**；G/S 按各清单行级别定义；Bug 模式按 `bug-pattern-checklist.md` 头部映射（Blocker->P0, Major->P1, Info->P2）。已**优先执行** `scan-all-rules.sh`（命中 M016，P0=0/P1=1/P2=0，52/222 规则），随后由 LLM 完成其余条目。驱动 checklist：`.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/2026-12-15-todo-create-cr-checklist.md`。
>
> **验证环境说明**：本环境无 Maven（仅有 JDK 17，无本地 Maven 仓库），编译与单测无法执行，与 impl.md 声明的验证缺口一致；本报告结论基于自动化规则扫描 + 人工静态审查，动态行为以既有测试用例设计为旁证。

---

## 1. Review Scope

| Item | Value |
|----|-----|
| `.java` file count | `4` |
| Changed lines | commit `35112f7`（Coding Implementation 阶段产物；输入清单声明 4 个 `.java` + 1 个模块 README + 1 个 impl 报告） |

| Class/Interface | Path | Role (optional) |
|---------|------|--------------|
| `TodoServiceImpl` | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | 业务服务：事务、租户校验、R06/R07 字段规整、DTO 转换 |
| `CreateTodoRequest` | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | 入参对象：JSR-303 校验（R01/R02/R03） |
| `GlobalExceptionHandler` | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | 全局异常转换（新增 HttpMessageNotReadableException 处理） |
| `TodoServiceImplTest` | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | 单元测试（新增 R06/R07 边界用例） |
| `README.md`（skip，非 Java） | `docs/modules/todo/README.md` | 模块文档同步 R06/R07 |

---

## 2. Issue Count

| P0 | P1 | P2 |
|----|----|-----|
| 0 | 2 | 4 |

---

## 3. Step 2 — Functionality (REQ)

### REQ-1 ~ REQ-3: 入参校验（R01/R02/R03）

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| name 空/纯空白 → TODO_001「事项名称不能为空」 | ✅ | design.md 5.1.3.1 R01 | `CreateTodoRequest.java:27` `@NotBlank`；`GlobalExceptionHandler.java:55-64` | |
| name > 200 → TODO_001「事项名称过长」 | ✅ | design.md 5.1.3.1 R02 | `CreateTodoRequest.java:21,28` `@Size(max=200)` | 提示语与 impl.md 变更声明一致 |
| description > 2000 → TODO_002「事项描述过长」 | ✅ | design.md 5.1.3.1 R03 | `CreateTodoRequest.java:24,32`；`GlobalExceptionHandler.java:115-119` 非 name 字段映射 TODO_002 | |

### REQ-4: 创建成功返回完整出参（R04）

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| 返回 id/name/description/gmtCreate（yyyy-MM-dd HH:mm:ss） | ✅ | design.md 5.1.3.1 R04 + 5.1.2 出参表 | `TodoServiceImpl.java:91-103`；测试 `TodoServiceImplTest.java:71-99` 全字段断言 | |

### REQ-5: 租户校验（R05）

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| tenantId 为 null/""/" " → TODO_003 且不写库 | ✅ | design.md 5.1.3.1 R05 | `TodoServiceImpl.java:45-47`；测试 `TodoServiceImplTest.java:148-160` 参数化 + `verify(never())` | |

### REQ-6/REQ-7: 字段规整（R06/R07，本期新增实现项）

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| description 为 null/纯空白 → 按 null 入库 | ✅ | design.md 5.1.3.1 R06 | `TodoServiceImpl.java:77-79`；测试 `:105-120,126-141` | |
| name/description 首尾空白 trim 后入库 | ✅ | design.md 5.1.3.1 R07 | `TodoServiceImpl.java:75,78`；测试 `:126-141` | |

### REQ-8 ~ REQ-11: 异常与事务

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| 请求体缺失/JSON 解析失败 → TODO_001（HTTP 200） | ✅ | design.md 5.1.3.1 异常场景表 | `GlobalExceptionHandler.java:85-91`（本期新增处理器） | |
| HTTP 状态码约定：业务 200 / 系统 500 | ✅ | design.md 全局约定 | `GlobalExceptionHandler.java:38-47,72-77,99-104` | |
| 单表 INSERT 本地事务，失败回滚 | ✅ | design.md 5.1.3.1 事务说明 | `TodoServiceImpl.java:42` `@Transactional(rollbackFor = Exception.class)`，public 方法 | |
| 影响行数不为 1 → TODO_500 + error 日志 | ✅ | impl.md 既有覆盖声明 | `TodoServiceImpl.java:52-55`；测试 `:166-175` | |

**功能符合性结论**：系分 R01–R07、异常场景、HTTP 状态码约定、事务要求全部落地，未发现功能性不符合（无 P0）。

---

## 4. Step 3 — Readability Check

| Result | Notes (write Ax.x and `path:line` for violations) |
|------|--------------------------------|
| ⚠️ | A1-A6 全部 ✅（命名/分层/import 顺序/4 空格缩进/无通配 import/@Override 齐全/常量规范）。**A7 ⚠️（P2）**：代码注释中的业务规则编号与系分不一致——`TodoServiceImpl.java:44` 注释「业务规则 R04」实为系分 R05（租户校验，R04 是返回完整出参）；`TodoServiceImplTest.java:68` 注「R03」实为 R04、`:144` 注「R04」实为 R05。模块 README 规则表编号正确，仅代码注释错位 |

---

## 5. Step 4 — Reliability Check

> 预扫描：`bash scan-all-rules.sh src/main/java/com/example/todo src/test/java/com/example/todo` → `[P1] M016 — JavaTimeDefaultTimeZone: TodoServiceImpl.java:71`，Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned。其余条目由 LLM 逐条核查（详见 checklist §4）。

| Domain | Reference | Result | Severity | Notes (list hit IDs or "scanned, no hits") |
|----|------|------|------|-------------------------------------|
| Reliability | `reliability-checklist.md` G1-G17 | ⚠️ | P1/P2 | 命中：**G14.3/G14.4（P1）** 时间获取与格式化未显式指定时区（`TodoServiceImpl.java:71,30`）；**G14.2（P1）** 租户 ID 来自用户可控请求头 `X-Tenant-Id`（`TodoController.java:34`，系分假设 A01 待确认）；**G11.3（P2）** `TodoServiceImpl.java:75` name 依赖 Web 层校验契约、Service 无防御；**G16.1（P2）** 核心路径无指标埋点（系分 7.1 规划在 AOP/平台层）。G2.1 幂等：系分 5.1.3.1 明确豁免（纯新增、重复提交按 A06 多条记录）。其余 N/A |
| Security | `security-checklist.md` S1-S10 | ⚠️ | P1 | 命中：**S8.1（P1）** 登录态/租户来源依赖统一认证假设 A01，与 G14.2 合并跟踪。S1.1 ✅（MyBatis `#{}` 参数化）、S8.2 ✅（POST）、S9.1/S9.2 ✅（无硬编码凭证、日志无敏感信息）；其余 N/A |
| Bug Pattern | `bug-pattern-checklist.md` B/M/I (120) | ❌ | P1 | 预扫描 + LLM 复核命中：**M016（Major→P1）** `TodoServiceImpl.java:71` `LocalDateTime.now()` 依赖系统默认时区。正向确认：B022/B049/B050/B052（时间格式用法正确）、B076（@Transactional 在 public 方法）、B055/B079/B080/M020/M026（测试与覆写规范）；其余 110+ 项 N/A（无数组/集合修改/线程池/Optional/BigDecimal/switch 等场景） |

---

## 6. Step 5 — Custom Extension Check

| Domain | Reference | Result | Severity | Notes (list hit IDs or "custom rules not enabled") |
|----|------|------|------|------------------------------------------|
| Custom Extension | `customized-checklist.md` U* | N/A | - | N/A (custom rules not enabled)：清单仅含示例项，项目未启用自定义规则 |

---

## 7. Conclusion

- **Merge Recommendation**: **Merge after fix**（无 P0 阻断项；建议合并前修复 2 项 P1，或在合并后、查询类功能上线前必须闭环 S8.1/G14.2）
- **P0**: 无。
- **P1/P2**:
  1. **P1 M016/G14.3/G14.4** `TodoServiceImpl.java:71,30` — 显式指定时区（如 `LocalDateTime.now(ZoneId.systemDefault())` 或统一 `ZoneId` 常量），避免容器时区配置差异导致落库/展示时间漂移。
  2. **P1 G14.2/S8.1** `TodoController.java:34`（诱因，变更外文件）+ `TodoServiceImpl.java:45` — `X-Tenant-Id` 为用户可控请求头（系分假设 A01 待确认）；接入统一认证拦截器前不得扩展查询/更新/删除接口，并在系分中闭环 A01 确认。
  3. **P2 A7** `TodoServiceImpl.java:44`、`TodoServiceImplTest.java:68,144` — 对齐注释中的业务规则编号（R04→R05 等）。
  4. **P2 G11.3** `TodoServiceImpl.java:75` — 补充 `request`/`name` 非空防御或在 Javadoc 中显式声明「入参须经 Web 层校验」契约。
  5. **P2** `GlobalExceptionHandler.java:58-60,115-119` — `fieldError == null` 时错误码回退为 TODO_002，与通用提示 `MSG_PARAM_INVALID` 语义不齐，建议该分支返回通用参数错误码（或 TODO_001）。
  6. **P2 G16.1** — 核心路径补充调用量/成功率/耗时指标埋点（落实系分 7.1）。
- **One-liner**: 功能与系分 100% 对齐、测试覆盖完善、无 P0 阻断；主要残余风险为时间时区硬编码默认值与租户头透传的安全前提（A01），整体质量良好。

---

## 7.1 Issue Snippets (Required)

### Issue 1

- **P1** `M016` / `G14.3` / `G14.4` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71` — `LocalDateTime.now()` 与 `DateTimeFormatter` 均依赖 JVM 系统默认时区，容器/多地域部署时区不一致会导致落库时间与展示时间漂移。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:29-30, 70-75`

```java
L29|    /** 待办事项时间字段输出格式 */
L30|    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
...
L70|    private TodoItemDO buildTodoItemDO(CreateTodoRequest request, String tenantId) {
L71|        LocalDateTime now = LocalDateTime.now(); // Issue: 未显式指定 ZoneId，依赖系统默认时区
L72|        TodoItemDO todoItemDO = new TodoItemDO();
L73|        todoItemDO.setTenantId(tenantId);
L74|        // 业务规则 R07：名称与描述去除首尾空白后存储
L75|        todoItemDO.setName(request.getName().trim());
```

### Issue 2

- **P1** `G14.2` / `S8.1` `src/main/java/com/example/todo/controller/TodoController.java:34`（变更外关联文件）— 租户 ID 由用户可控请求头 `X-Tenant-Id` 直接透传，未经认证拦截器改写；系分假设 A01「待确认」。当前仅创建接口影响有限（数据归属错乱），但一旦扩展查询接口即构成水平越权。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:43-47`（Service 侧信任传入值，按设计契约正确）

```java
L43|    public TodoItemDTO createTodo(CreateTodoRequest request, String tenantId) {
L44|        // 业务规则 R04：租户 ID 必须来自登录上下文
L45|        if (!StringUtils.hasText(tenantId)) { // Issue 关联: tenantId 上游来源为用户可控 Header（A01 待确认）
L46|            throw new BusinessException(TodoErrorCode.TENANT_INFO_MISSING, TodoErrorCode.MSG_TENANT_INFO_MISSING);
L47|        }
```

### Issue 3

- **P2** `A7` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:44` — 注释标注「业务规则 R04」与系分编号不符（系分 5.1.3.1 中租户校验为 R05，R04 为返回完整出参）；测试类注释存在同样错位。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:43-47`

```java
L43|    public TodoItemDTO createTodo(CreateTodoRequest request, String tenantId) {
L44|        // 业务规则 R04：租户 ID 必须来自登录上下文 // Issue: 应为 R05
L45|        if (!StringUtils.hasText(tenantId)) {
L46|            throw new BusinessException(TodoErrorCode.TENANT_INFO_MISSING, TodoErrorCode.MSG_TENANT_INFO_MISSING);
L47|        }
```

### Issue 4

- **P2** `G11.3` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:75` — `request.getName().trim()` 无防御性非空校验，完全依赖 Web 层 `@NotBlank` 契约；Service 被其他入口直接调用时 name 为 null 会抛 NPE（由全局兜底转 TODO_500）。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:70-79`

```java
L70|    private TodoItemDO buildTodoItemDO(CreateTodoRequest request, String tenantId) {
L71|        LocalDateTime now = LocalDateTime.now();
L72|        TodoItemDO todoItemDO = new TodoItemDO();
L73|        todoItemDO.setTenantId(tenantId);
L74|        // 业务规则 R07：名称与描述去除首尾空白后存储
L75|        todoItemDO.setName(request.getName().trim()); // Issue: 依赖 Web 层校验契约，无防御
L76|        // 业务规则 R06：描述为空时按 null 存储，不做默认值填充
L77|        String description = request.getDescription();
L78|        String trimmedDescription = description == null ? null : description.trim();
L79|        todoItemDO.setDescription(StringUtils.hasLength(trimmedDescription) ? trimmedDescription : null);
```

### Issue 5

- **P2** `GlobalExceptionHandler.java:58-60,115-119` — 当 `fieldError == null`（如非字段级校验失败）时 `field` 为空串，`resolveValidationErrorCode` 回退返回 TODO_002（描述过长），与提示语「请求参数校验失败」语义不齐。
  Snippet range: `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:58-63, 115-119`

```java
L58|        FieldError fieldError = e.getBindingResult().getFieldError();
L59|        String field = fieldError == null ? "" : fieldError.getField();
L60|        String message = fieldError == null ? TodoErrorCode.MSG_PARAM_INVALID : fieldError.getDefaultMessage();
L61|
L62|        LOGGER.warn("请求参数校验失败, field:{}, errorMessage:{}", field, message);
L63|        return ResponseEntity.ok(ApiResponse.error(resolveValidationErrorCode(field), message)); // Issue: fieldError==null 时映射为 TODO_002
...
L115|    private String resolveValidationErrorCode(String field) {
L116|        return CreateTodoRequest.FIELD_NAME.equals(field)
L117|                ? TodoErrorCode.PARAM_NAME_INVALID
L118|                : TodoErrorCode.PARAM_DESCRIPTION_INVALID;
L119|    }
```

### Issue 6

- **P2** `G16.1` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:57-59` — 核心路径仅有日志，无调用量/成功率/耗时指标埋点；系分 7.1 监控点依赖 AOP/监控平台，建议后续补齐。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:57-60`

```java
L57|        if (LOGGER.isInfoEnabled()) {
L58|            LOGGER.info("新增待办事项成功, id:{}, tenantId:{}", todoItemDO.getId(), tenantId); // Issue 关联: 仅日志，无指标埋点
L59|        }
L60|        return convertToDTO(todoItemDO);
```

---

## 8. Fix Task List

### P0

- 无（No P0 items）.

### P1

- [ ] **P1** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71,30` — 为 `LocalDateTime.now()` 与 `DATE_TIME_FORMATTER` 显式指定 ZoneId（统一时区常量），消除系统默认时区依赖（M016/G14.3/G14.4）
- [ ] **P1** `S8.1` / `G14.2` — 在系分中闭环假设 A01：接入统一认证拦截器改写租户上下文后再上线任何查询/更新/删除接口；过渡期在接口文档中标注 `X-Tenant-Id` 仅为内部联调透传

### P2 (Optional)

- [ ] **P2** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:44` — 修正注释业务规则编号 R04→R05；同步修正 `TodoServiceImplTest.java:68`（R03→R04）与 `:144`（R04→R05）（A7）
- [ ] **P2** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:75` — 为 `request`/`name` 增加防御性非空校验，或在 `createTodo` Javadoc 显式声明入参须经 Web 层校验的契约（G11.3）
- [ ] **P2** `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:58-63` — `fieldError == null` 分支改返回通用参数错误码（或 TODO_001），使错误码与 `MSG_PARAM_INVALID` 语义一致
- [ ] **P2** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:57-59` — 核心路径补充调用量/成功率/耗时指标埋点，落实系分 7.1 监控点（G16.1）
