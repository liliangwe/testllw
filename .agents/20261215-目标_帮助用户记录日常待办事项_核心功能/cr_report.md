# Code Review Report

> **Change** `新增待办事项（R06/R07、事务与请求体解析异常处理补齐）` · **Branch** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-0789cde1-b8d1-44df-b9b9-411b2f868f0d` · **Commit** `35112f7` · **Date** `2026-12-15` · **Reviewer** AI
>
> **说明**：已先执行 `references/script/scan-all-rules.sh` 对本次变更的 4 个 Java 文件完成预扫，再按 Step 2→3→4→5 由 LLM 补全脚本未覆盖规则与误报复核。
> **动态验证说明**：当前环境无 `mvn`（`command -v mvn` 无输出），无法执行编译与单元测试；本次结论基于静态代码审查、脚本预扫与测试代码审阅。

---

## 1. Review Scope

| Item | Value |
|----|-----|
| `.java` file count | `4` |
| Changed lines | `+46 / -4` |

| Class/Interface | Path | Role |
|---------|------|------|
| `GlobalExceptionHandler` | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | 全局异常处理（新增请求体解析异常处理） |
| `CreateTodoRequest` | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | 入参校验对象（校验提示语对齐系分 R02/R03） |
| `TodoServiceImpl` | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | 业务服务（事务、R06/R07 字段规整） |
| `TodoServiceImplTest` | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | 单元测试（新增 R06/R07 用例） |

> 非 Java 变更：`docs/modules/todo/README.md`（+2）、`.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/impl.md`（+113），在 Step 1 队列中标记 `skip`。

---

## 2. Issue Count

| P0 | P1 | P2 |
|----|----|----|
| 0 | 1 | 3 |

---

## 3. Step 2 — Functionality (REQ)

> REQ 来源：`.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/design.md` 第 5.1.2 / 5.1.3.1 节（F01 新增待办事项，R01–R07 与异常场景表）。

### REQ-1: R01/R02 事项名称必填且 ≤200 字符

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| 名称为空/纯空白或超长时返回 `TODO_001`，提示「事项名称不能为空 / 事项名称过长」 | ✅ | design §5.1.3.1 R01、R02；§5.1.2 入参表 | `CreateTodoRequest.java:27-28`（`@NotBlank` + `@Size(max=200)`）；`GlobalExceptionHandler.java:55-64,115-119` | 校验消息已与系分 R02 对齐 |

### REQ-2: R03 事项描述选填且 ≤2000 字符

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| description 超长返回 `TODO_002`，提示「事项描述过长」 | ✅ | design §5.1.3.1 R03；§5.1.2 入参表 | `CreateTodoRequest.java:32`（`@Size(max=2000)`）；`GlobalExceptionHandler.java:115-119` | 字段映射 `description` → `TODO_002` |

### REQ-3: R04 创建成功后返回完整待办事项信息

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| 成功返回 `id/name/description/gmtCreate`，时间格式 `yyyy-MM-dd HH:mm:ss` | ✅ | design §5.1.2 出参表；§5.1.3.1 R04 | `TodoServiceImpl.java:60,91-103`；`TodoServiceImplTest.java:70-99` | `convertToDTO` 字段与格式一致 |

### REQ-4: R05 租户 ID 必须非空，缺失返回 `TODO_003`

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| tenantId 为 null/空串/空白串时抛出 `BusinessException(TODO_003)` 且不写库 | ✅ | design §5.1.3.1 R05；§5.1.2 请求头 `X-Tenant-Id` | `TodoServiceImpl.java:45-47`；`TodoServiceImplTest.java:148-160` | 由 Web 层透传租户 ID（design §4.3 说明） |

### REQ-5: R06 描述为空时按 `null` 存储

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| description 为 null 或纯空白时以 `null` 入库，不做默认值填充 | ✅ | design §5.1.3.1 R06 | `TodoServiceImpl.java:76-79`；`TodoServiceImplTest.java:104-120,125-141` | `trim` 后为空串统一映射为 `null` |

### REQ-6: R07 名称与描述去除首尾空白后存储

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| name/description 去除首尾空白后入库 | ✅ | design §5.1.3.1 R07 | `TodoServiceImpl.java:74-79`；`TodoServiceImplTest.java:125-141` | 新增测试覆盖 name 前后空格与空白 description |

### REQ-7: 请求体缺失或 JSON 解析失败返回 `TODO_001`（HTTP 200）

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| `HttpMessageNotReadableException` 由全局异常处理器转换为 `TODO_001` | ✅ | design §5.1.3.1 异常场景表第 1 行 | `GlobalExceptionHandler.java:85-91` | 返回 `ApiResponse.error(TODO_001, MSG_PARAM_INVALID)` + HTTP 200 |

### REQ-8: 新增流程使用本地事务

| Scenario | Result | Spec Evidence | Code Evidence | Notes |
|----------|------|----------|----------|------|
| 单表单条 INSERT 使用 `@Transactional`，失败回滚 | ✅ | design §5.1.3.1 事务说明 | `TodoServiceImpl.java:41-43` | `rollbackFor = Exception.class`，public 方法，事务切面生效 |

**结论**：F01 及 R01–R07、异常处理、事务要求均实现，未发现功能不符合项（无 P0）。

---

## 4. Step 3 — Readability Check

| Result | Notes |
|------|--------------------------------|
| ⚠️ | A1–A7 代码格式、命名、Javadoc 均通过（4 空格缩进、无 Tab、行宽 ≤120 字符、无通配符 import、import 分组有序、public 方法均有 Javadoc）。**P2 备注**：部分注释/文档仍沿用旧系分规则编号，与当前 design.md R01–R07 不一致：`TodoServiceImpl.java:44` 将租户校验标注为 R04（应为 R05）；`TodoServiceImplTest.java:68` 标注 R03、`:144` 标注 R04（应为 R04/R05）；`docs/modules/todo/README.md:15` 将租户校验标注为 R04（同文件 R05 行已为 R05）。建议统一为当前系分编号，避免误导维护者。 |

---

## 5. Step 4 — Reliability Check

### 5.1 脚本预扫输出（`scan-all-rules.sh`）

```text
=== Step 4 Rule Scan (B/M/I + A/S/G) ===
Targets: src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java src/main/java/com/example/todo/model/request/CreateTodoRequest.java src/main/java/com/example/todo/service/impl/TodoServiceImpl.java src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java
Engine:  ripgrep


[P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71

=== Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned ===
```

### 5.2 综合结论

| Domain | Reference | Result | Severity | Notes |
|----|------|------|------|-------------------------------------|
| Reliability | `reliability-checklist.md` G1-G17 | ⚠️ | P1/P2 | G14.3 命中（与 M016 同源）；G11.1/G16.2 P2 见下；其余扫描无命中 |
| Security | `security-checklist.md` S1-S10 | ✅ | — | 无安全风险命中（详见 §5.4） |
| Bug Pattern | `bug-pattern-checklist.md` B/M/I (120) | ⚠️ | P1 | 预扫命中 `M016` `TodoServiceImpl.java:71`；其余 119 条逐条核对无命中 |

### 5.3 问题明细

- **P1** `M016` / `G14.3` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71` — `LocalDateTime.now()` 依赖 JVM 默认时区，跨环境部署时创建时间可能与数据库 `serverTimezone` 不一致；应显式指定时区（如 `ZoneId.of("Asia/Shanghai")`）或统一采用 UTC。该行虽为存量代码（此次仅因同方法内 R06/R07 改动进入 diff hunk），仍属于本次修改方法范围，建议一并修复。
- **P2** `G11.1` `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:85-91` — 新增 `HttpMessageNotReadableException` 处理分支无单元测试覆盖（当前仅有 Service 层单测，无 Controller/异常处理测试），建议补充切片测试验证 `TODO_001` + HTTP 200。
- **P2** `G16.2` `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:88` — 请求体解析失败日志仅输出 `e.getMessage()`，缺少请求路径、tenantId 等可追溯上下文，排障定位困难。
- **P2** 注释/文档规则编号与系分不一致（`TodoServiceImpl.java:44`、`TodoServiceImplTest.java:68,144`、`docs/modules/todo/README.md:15`），同 §4。

> 其他核对结论：G2.1（幂等）按设计 A06 明确「重复提交视为多条待办事项、无需幂等键」，标记 N/A；G3 事务边界仅含本地单表 INSERT，无外部 I/O；G4/S1 SQL 全部 `#{}` 参数化（`TodoItemMapper.xml:9`）；G8 无空 catch、无资源泄漏；G16.3 日志级别正确（业务校验 WARN、系统异常 ERROR）；G16.4 无 `printStackTrace`。

### 5.4 安全核对

- S1.1 SQL 使用 `#{}` 参数化，无 `${}` / 字符串拼接：✅
- S9.1 凭证未硬编码（`application.yml` 环境变量注入）：✅
- S9.2 日志仅输出 name/tenantId，无敏感凭证：✅
- S8.2 创建操作使用 POST：✅
- 其余 S2–S7、S10 与本次改动无关或纯 JSON 后端场景：N/A

---

## 6. Step 5 — Custom Extension Check

| Domain | Reference | Result | Severity | Notes |
|----|------|------|------|------------------------------------------|
| Custom Extension | `customized-checklist.md` U* | N/A | — | N/A (custom rules not enabled)，仅含示例项，无项目级自定义规则 |

---

## 7. Conclusion

- **Merge Recommendation**: 修复后合并（无 P0 阻塞；P1 1 条、P2 3 条）
- **P0**: 无
- **P1/P2**:
  1. **P1** `M016` / `G14.3` — `TodoServiceImpl.java:71` `LocalDateTime.now()` 未显式指定时区
  2. **P2** `G11.1` — `GlobalExceptionHandler.java:85-91` 新增异常处理分支缺少单元测试
  3. **P2** `G16.2` — `GlobalExceptionHandler.java:88` 解析失败日志缺少请求上下文
  4. **P2** — `TodoServiceImpl.java:44`、`TodoServiceImplTest.java:68,144`、`README.md:15` 注释/文档规则编号沿用旧系分编号
- **One-liner**: 本次编码补齐了 R06/R07、事务与请求体解析异常处理，功能与系分一致、代码规范良好；无阻塞项，建议修复时区一致性与注释编号并补充异常处理测试。

---

## 7.1 Issue Snippets (Required)

### P1

- **P1** `M016` / `G14.3` `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71` — `LocalDateTime.now()` 依赖 JVM 默认时区，跨环境部署存在时间不一致风险。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:70-82`

```java
L70|    private TodoItemDO buildTodoItemDO(CreateTodoRequest request, String tenantId) {
L71|        LocalDateTime now = LocalDateTime.now();
L72|        TodoItemDO todoItemDO = new TodoItemDO();
L73|        todoItemDO.setTenantId(tenantId);
L74|        // 业务规则 R07：名称与描述去除首尾空白后存储
L75|        todoItemDO.setName(request.getName().trim());
L76|        // 业务规则 R06：描述为空时按 null 存储，不做默认值填充
L77|        String description = request.getDescription();
L78|        String trimmedDescription = description == null ? null : description.trim();
L79|        todoItemDO.setDescription(StringUtils.hasLength(trimmedDescription) ? trimmedDescription : null);
L80|        todoItemDO.setGmtCreate(now);
L81|        todoItemDO.setGmtModified(now);
L82|        return todoItemDO;
```

### P2

- **P2** `G11.1` `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:85-91` — 新增请求体解析异常处理分支无对应单元测试。
  Snippet range: `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:85-91`

```java
L85|    @ExceptionHandler(HttpMessageNotReadableException.class)
L86|    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadableException(
L87|            HttpMessageNotReadableException e) {
L88|        LOGGER.warn("请求体解析失败, errorMessage:{}", e.getMessage());
L89|        return ResponseEntity.ok(ApiResponse.error(TodoErrorCode.PARAM_NAME_INVALID,
L90|                TodoErrorCode.MSG_PARAM_INVALID));
L91|    }
```

- **P2** `G16.2` `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:88` — 异常日志仅记录 `e.getMessage()`，缺少请求路径/tenantId 等可追溯上下文。
  Snippet range: `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:85-91`

```java
L85|    @ExceptionHandler(HttpMessageNotReadableException.class)
L86|    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadableException(
L87|            HttpMessageNotReadableException e) {
L88|        LOGGER.warn("请求体解析失败, errorMessage:{}", e.getMessage());
L89|        return ResponseEntity.ok(ApiResponse.error(TodoErrorCode.PARAM_NAME_INVALID,
L90|                TodoErrorCode.MSG_PARAM_INVALID));
L91|    }
```

- **P2** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:44` — 注释将租户校验标注为 R04，与当前系分 R05 不一致（同类问题见 `TodoServiceImplTest.java:68,144`、`docs/modules/todo/README.md:15`）。
  Snippet range: `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:44-47`

```java
L44|        // 业务规则 R04：租户 ID 必须来自登录上下文
L45|        if (!StringUtils.hasText(tenantId)) {
L46|            throw new BusinessException(TodoErrorCode.TENANT_INFO_MISSING, TodoErrorCode.MSG_TENANT_INFO_MISSING);
L47|        }
```

> 非 Java 文档位置 `docs/modules/todo/README.md:15` 的同类编号问题：N/A (non-Java)。

---

## 8. Fix Task List

### P0

- 无待修复项。

### P1

- [ ] **P1** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71` — 将 `LocalDateTime.now()` 改为显式指定时区的写法（如 `LocalDateTime.now(ZoneId.of("Asia/Shanghai"))`），与数据库 `serverTimezone` 保持一致

### P2

- [ ] **P2** `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:85-91` — 补充 `HttpMessageNotReadableException` 处理分支的切片/单元测试，断言返回 `TODO_001` 且 HTTP 200
- [ ] **P2** `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:88` — 为请求体解析失败日志补充请求路径/tenantId 等可追溯上下文
- [ ] **P2** `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:44` — 将注释与文档中的规则编号统一为当前系分 R01–R07（同步修正 `TodoServiceImplTest.java:68,144` 与 `docs/modules/todo/README.md:15`）
