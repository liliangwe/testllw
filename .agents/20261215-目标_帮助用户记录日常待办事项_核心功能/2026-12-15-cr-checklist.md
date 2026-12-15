# Code Review Checklist

> **Change** 待办事项核心功能-新增待办事项（R05 自增主键回填校验 + 时区显式化） . **Branch/Commit** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-3a1afdd0-a432-454b-9ed4-56a9bfbead41` / `7fecb2c` . **Date** `2026-12-15`
>
> **AI**: Sole progress source; status only uses `⬜` `✅` `❌` `⚠️` `N/A`.
>
> **Completion Criteria**: All checkoff items must change from `⬜` to another status; `N/A` requires a reason.
>
> **Execution Order (mandatory)**: `scan-all-rules.sh` run on `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` and `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` -> `=== No findings. 52/222 rules scanned ===` (exit 0). LLM completed remaining items per Step 2-5.

---

## Step 1 — Execution Queue (Artifact A)

| # | File (repository relative path) | Ownership Reason | Step2 | Step3 | G1 | G2 | G3 | G4 | G5 | G6 | G7 | G8 | G9 | G10 | G11 | G12 | G13 | G14 | G15 | G16 | G17 | S1 | S2 | S3 | S4 | S5 | S6 | S7 | S8 | S9 | S10 | Overall Status |
|---|----------------------|----------|-------|-------|----|----|----|----|----|----|----|----|----|-----|----|----|----|----|----|----|----|----|----|----|-----|-----|-----|-----|-----|-----|-----|--------|
| 1 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | REQ-F01 (R05/§6.3) | ✅ | ✅ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | ✅ | ✅ | N/A | ✅ | ✅ | N/A | ✅ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | N/A | ✅ reviewed |
| 2 | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | REQ-F01 (R05/§6.3) 测试 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |

- Expanded from `git show --name-only 7fecb2c` (2 `.java` files; `coding_standards_check.md` is non-Java documentation, skip).
- **Guard**: `.java` files exist -> review continues.

---

## Step 2 — Functionality (Artifact B)

| REQ | Scenario | Spec Evidence (original text/section) | Associated File | Status | Code Evidence (file/test/interface) |
|-----|----------|----------------------|----------|------|----------------------------|
| REQ-F01 | R05：持久化受影响行数必须为 1，否则返回 `TODO_500` | design §5.1.3.1 业务规则 R05 / 异常场景表 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:53-57`；`TodoServiceImplTest.java:149-158` |
| REQ-F01 | 自增主键未回填（`id` 为 null）视为落库异常，返回 `TODO_500` | design §5.1.3.1 异常场景表 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:59-63`；`TodoServiceImplTest.java:163-173` |
| REQ-F01 | R05/§6.3：`gmtCreate` / `gmtModified` 由应用代码取当前时间写入，避免应用与数据库时区差异 | design §5.1.3.1 R05 / §6.3 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:32-33,79,84-85`；`application.yml` `serverTimezone=Asia/Shanghai` |
| REQ-F01 | R03：成功返回 `id/name/description/gmtCreate`（`yyyy-MM-dd HH:mm:ss`），不返回 `tenantId` | design §5.1.2 出参表 / R03 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:65-68,95-107`；`TodoServiceImplTest.java:70-124` |
| REQ-F01 | R04：`tenantId` 非空白，否则 `TODO_003` | design §5.1.3.1 R04 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:46-49`；`TodoServiceImplTest.java:131-143` |
| REQ-F01 | `TODO_500` 对应 HTTP 500 | design §5.0 全局约定 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | ✅ | `GlobalExceptionHandler.java:38-41`（跨文件核对） |

---

## Step 3 — Readability Check (Artifact C)

| ID | Check Item | Status | Notes (write `path:line` for hits) |
|----|--------|------|----------------------------|
| A1 | Source file format | ✅ | 编码 UTF-8，文件名=类名，无 Tab |
| A2 | Source file structure/import order | ✅ | package -> import -> class；无 `import *`；static/非 static 分组；ASCII 升序 |
| A3 | Code style | ✅ | K&R 大括号、4 空格缩进、行宽 ≤120（`awk length>120` 无输出）、空行分隔成员 |
| A4 | Naming conventions | ✅ | 类 UpperCamelCase、方法/变量 lowerCamelCase、常量 UPPER_SNAKE_CASE、测试类名 `TodoServiceImplTest` |
| A5 | Coding practices | ✅ | 覆写方法带 `@Override`；无空 catch；静态方法经类名调用 |
| A6 | Specific element styles | ✅ | 无数组 C 风格、无 switch、修饰符顺序 `private static final` 合法 |
| A7 | Javadoc conventions | ✅ | public 类/方法与私有方法均含 Javadoc；`@param/@return` 顺序正确 |

---

## Step 4 — Reliability Check (Artifact D)

### 4.1 Bug Patterns (`bug-pattern-checklist.md`)

> Pre-scan: `scan-all-rules.sh` -> `=== No findings. 52/222 rules scanned ===` (exit 0). Script-uncovered rules checked item-by-item by LLM.

| ID | Status | Notes |
|----|------|-------|
| B001 | ✅ | reviewed, no hit |
| B002 | ✅ | reviewed, no hit |
| B003 | ✅ | reviewed, no hit |
| B004 | ✅ | reviewed, no hit |
| B005 | ✅ | reviewed, no hit |
| B006 | ✅ | reviewed, no hit |
| B007 | ✅ | reviewed, no hit |
| B008 | ✅ | reviewed, no hit |
| B009 | ✅ | reviewed, no hit |
| B010 | ✅ | reviewed, no hit |
| B011 | ✅ | reviewed, no hit |
| B012 | ✅ | reviewed, no hit |
| B013 | ✅ | reviewed, no hit |
| B014 | ✅ | reviewed, no hit |
| B015 | ✅ | reviewed, no hit |
| B016 | ✅ | reviewed, no hit |
| B017 | ✅ | reviewed, no hit |
| B018 | ✅ | reviewed, no hit |
| B019 | ✅ | reviewed, no hit |
| B020 | ✅ | reviewed, no hit |
| B021 | ✅ | reviewed, no hit |
| B022 | ✅ | DateTimeFormatter is immutable/thread-safe; static reuse valid |
| B023 | ✅ | reviewed, no hit |
| B024 | ✅ | reviewed, no hit |
| B025 | ✅ | reviewed, no hit |
| B026 | ✅ | reviewed, no hit |
| B027 | ✅ | reviewed, no hit |
| B028 | ✅ | reviewed, no hit |
| B029 | ✅ | reviewed, no hit |
| B030 | ✅ | reviewed, no hit |
| B031 | ✅ | reviewed, no hit |
| B032 | ✅ | reviewed, no hit |
| B033 | ✅ | reviewed, no hit |
| B034 | ✅ | reviewed, no hit |
| B035 | ✅ | reviewed, no hit |
| B036 | ✅ | reviewed, no hit |
| B037 | ✅ | reviewed, no hit |
| B038 | ✅ | reviewed, no hit |
| B039 | ✅ | reviewed, no hit |
| B040 | ✅ | reviewed, no hit |
| B041 | ✅ | reviewed, no hit |
| B042 | ✅ | reviewed, no hit |
| B043 | ✅ | reviewed, no hit |
| B044 | ✅ | reviewed, no hit |
| B045 | ✅ | reviewed, no hit |
| B046 | ✅ | reviewed, no hit |
| B047 | ✅ | reviewed, no hit |
| B048 | ✅ | reviewed, no hit |
| B049 | ✅ | reviewed, no hit |
| B050 | ✅ | reviewed, no hit |
| B051 | ✅ | reviewed, no hit |
| B052 | ✅ | reviewed, no hit |
| B053 | ✅ | reviewed, no hit |
| B054 | ✅ | reviewed, no hit |
| B055 | ✅ | Mockito when().thenAnswer() chain complete; invocation.getArgument(0) backfills id |
| B056 | ✅ | reviewed, no hit |
| B057 | ✅ | reviewed, no hit |
| B058 | ✅ | reviewed, no hit |
| B059 | ✅ | reviewed, no hit |
| B060 | ✅ | reviewed, no hit |
| B061 | ✅ | reviewed, no hit |
| B062 | ✅ | reviewed, no hit |
| B063 | ✅ | reviewed, no hit |
| B064 | ✅ | reviewed, no hit |
| B065 | ✅ | reviewed, no hit |
| B066 | ✅ | reviewed, no hit |
| B067 | ✅ | reviewed, no hit |
| B068 | ✅ | reviewed, no hit |
| B069 | ✅ | reviewed, no hit |
| B070 | ✅ | reviewed, no hit |
| B071 | ✅ | reviewed, no hit |
| B072 | ✅ | reviewed, no hit |
| B073 | ✅ | reviewed, no hit |
| B074 | ✅ | reviewed, no hit |
| B075 | ✅ | reviewed, no hit |
| B076 | ✅ | reviewed, no hit |
| B077 | ✅ | reviewed, no hit |
| B078 | ✅ | reviewed, no hit |
| B079 | ✅ | reviewed, no hit |
| B080 | ✅ | new test has assertThatThrownBy assertion |
| B081 | ✅ | reviewed, no hit |
| M001 | ✅ | reviewed, no hit |
| M002 | ✅ | reviewed, no hit |
| M003 | ✅ | reviewed, no hit |
| M004 | ✅ | reviewed, no hit |
| M005 | ✅ | reviewed, no hit |
| M006 | ✅ | reviewed, no hit |
| M007 | ✅ | reviewed, no hit |
| M008 | ✅ | reviewed, no hit |
| M009 | ✅ | reviewed, no hit |
| M010 | ✅ | reviewed, no hit |
| M011 | ✅ | reviewed, no hit |
| M012 | ✅ | reviewed, no hit |
| M013 | ✅ | reviewed, no hit |
| M014 | ✅ | reviewed, no hit |
| M015 | ✅ | reviewed, no hit |
| M016 | ✅ | fixed: LocalDateTime.now(ZONE_ID), ZoneId.of(Asia/Shanghai) at TodoServiceImpl.java:33,79 |
| M017 | ✅ | reviewed, no hit |
| M018 | ✅ | reviewed, no hit |
| M019 | ✅ | reviewed, no hit |
| M020 | ✅ | reviewed, no hit |
| M021 | ✅ | reviewed, no hit |
| M022 | ✅ | reviewed, no hit |
| M023 | ✅ | reviewed, no hit |
| M024 | ✅ | reviewed, no hit |
| M025 | ✅ | reviewed, no hit |
| M026 | ✅ | reviewed, no hit |
| M027 | ✅ | reviewed, no hit |
| I001 | ✅ | asserts BusinessException errorCode TODO_500 |
| I002 | ✅ | reviewed, no hit |
| I003 | ✅ | reviewed, no hit |
| I004 | ✅ | reviewed, no hit |
| I005 | ✅ | reviewed, no hit |
| I006 | ✅ | reviewed, no hit |
| I007 | ✅ | reviewed, no hit |
| I008 | ✅ | reviewed, no hit |
| I009 | ✅ | reviewed, no hit |
| I010 | ✅ | reviewed, no hit |

### 4.2 Reliability (`reliability-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| G1.1 | N/A | single INSERT, no read-then-write |
| G1.2 | N/A | no lock then update |
| G1.3 | N/A | no optimistic lock |
| G1.4 | N/A | no multi-resource lock order |
| G2.1 | ✅ | design A05 explicitly no idempotency dedup |
| G2.2 | N/A | no retry/schedule/MQ |
| G2.3 | N/A | no idempotency key agreement |
| G3.1 | N/A | single DB single table insert |
| G3.2 | N/A | no @Transactional around external IO |
| G4.1 | N/A | no SQL in changed files |
| G4.2 | N/A | no WHERE on indexed column |
| G4.3 | N/A | no large list query |
| G4.4 | N/A | N/A |
| G5.1 | N/A | no MQ |
| G6.1 | N/A | no cache |
| G6.2 | N/A | no cache/DB dual write |
| G7.1 | N/A | no scheduled task |
| G7.2 | N/A | no scheduled task |
| G8.1 | ✅ | failure logs ERROR then throws; no swallow |
| G8.2 | ✅ | only MySQL dependency, no RPC |
| G8.3 | N/A | no IO/connection/lock resource |
| G8.4 | N/A | no thread pool |
| G8.5 | N/A | no ThreadLocal |
| G8.6 | N/A | no thread pool |
| G9.1 | ✅ | DB exception mapped to TODO_500 via GlobalExceptionHandler |
| G9.2 | ✅ | connection-timeout 3000 in application.yml |
| G9.3 | N/A | no retry |
| G10.1 | ✅ | DTO/error code semantics explicit |
| G10.2 | N/A | first version, no compatibility requirement |
| G11.1 | ✅ | new logic covered by unit test with assertions |
| G11.2 | ✅ | null description/blank tenant/0 rows/id null/DB exception covered |
| G11.3 | ✅ | tenantId blank check before DB write |
| G11.4 | N/A | no numeric computation |
| G12.1 | N/A | non-financial scenario |
| G12.2 | N/A | non-financial scenario |
| G13.1 | ✅ | ERROR on failure, INFO on success |
| G14.1 | N/A | no amount |
| G14.2 | N/A | changed files do not read tenant header; tenantId param validated |
| G14.3 | ✅ | explicit Asia/Shanghai zone aligned with DB/Jackson config |
| G14.4 | ✅ | LocalDateTime formatting needs no zone |
| G15.1 | N/A | no schema change |
| G15.2 | N/A | new interface, no coexistence |
| G15.3 | N/A | no incompatible logic |
| G16.1 | N/A | metrics belong to design §7.1 follow-up, out of change scope |
| G16.2 | ✅ | error log at TodoServiceImpl.java:61 carries tenantId |
| G16.3 | ✅ | log levels correct |
| G16.4 | ✅ | no empty catch / printStackTrace |
| G17.1 | N/A | emergency switch is deployment concern, out of change scope |
| G17.2 | N/A | no degradation path required |
| G17.3 | N/A | no data change |
| G18.1 | N/A | not defined in reliability-checklist.md |
| G18.2 | N/A | not defined in reliability-checklist.md |
| G18.3 | N/A | not defined in reliability-checklist.md |

### 4.3 Security (`security-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| S1.1 | ✅ | mapper uses `#{}` only; no SQL in changed files |
| S1.2 | N/A | no dynamic order by/table/field |
| S1.3 | N/A | no like/in query |
| S2.1 | N/A | JSON API, no HTML/JS output |
| S2.2 | N/A | no rich text |
| S2.3 | N/A | no template engine |
| S3.1 | N/A | no external URL request |
| S3.2 | N/A | no redirect |
| S3.3 | N/A | no external call |
| S4.1 | N/A | no system command |
| S4.2 | N/A | no file/image operation |
| S5.1 | N/A | no XML parser |
| S5.2 | N/A | no XPath |
| S6.1 | N/A | no deserialization config |
| S6.2 | N/A | no polymorphic JSON type |
| S6.3 | N/A | no sensitive field |
| S7.1 | N/A | no file upload/download |
| S7.2 | N/A | no file path operation |
| S7.3 | N/A | no file storage |
| S8.1 | ✅ | tenant dimension validated; auth per design A01 interceptor |
| S8.2 | N/A | no endpoint method change |
| S8.3 | N/A | auto-increment id per design table spec |
| S8.4 | N/A | no cookie |
| S9.1 | ✅ | no hardcoded credential; only zone constant added |
| S9.2 | ✅ | logs only id/tenantId/affectedRows |
| S9.3 | N/A | internal service, transport/storage encryption not in scope |
| S9.4 | N/A | no random number |
| S10.1 | N/A | no CSRF token requirement in this change |
| S10.2 | N/A | no CORS config in changed files |
| S10.3 | N/A | no URL redirect |

---

## Step 5 — Custom Extension Check (Artifact E)

### 5.1 Custom Extension (`customized-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| U1.1 | N/A | custom rules not enabled (only example item exists) |
| U1.2 | N/A | custom rules not enabled |
| U1.3 | N/A | custom rules not enabled |
| U2.1 | N/A | custom rules not enabled |
| U2.2 | N/A | custom rules not enabled |
| U2.3 | N/A | custom rules not enabled |

---

## Final Check (Anti-Omission)

- [x] Each file in the execution queue has `Step2`, `Step3`, **S1-S10 / G1-G17** columns all non-`⬜` (except skipped files);
- [x] Every REQ/Scenario in Step 2 is non-`⬜`
- [x] A1-A7 in Step 3 are all non-`⬜`
- [x] All **G/S** and **B001-B081 / M001-M027 / I001-I010** IDs in Step 4 are non-`⬜` (`N/A` allowed, with reason)
- [x] All U* IDs in Step 5 are non-`⬜` (`N/A (custom rules not enabled)` allowed)
- [x] All `❌/⚠️` are written into report, including `ID + path:line`（无 ❌/⚠️ 项）
