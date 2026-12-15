# Code Review Checklist

> **Change** `新增待办事项（R06/R07、事务与请求体解析异常处理补齐）` · **Branch/Commit** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-0789cde1-b8d1-44df-b9b9-411b2f868f0d` / `35112f7` · **Date** `2026-12-15`
>
> **AI**: Sole progress source; status only uses `⬜` `✅` `❌` `⚠️` `N/A`.
>
> **Execution Order (mandatory)**: 已先运行 `references/script/scan-all-rules.sh` 对本次 4 个 Java 变更文件预扫，输出见 Step 4 备注；随后由 LLM 补全脚本未覆盖的 Step 2-5 项。

---

## Step 1 — Execution Queue (Artifact A)

| # | File | Ownership Reason | Step2 | Step3 | G1 | G2 | G3 | G4 | G5 | G6 | G7 | G8 | G9 | G10 | G11 | G12 | G13 | G14 | G15 | G16 | G17 | S1 | S2 | S3 | S4 | S5 | S6 | S7 | S8 | S9 | S10 | Overall Status |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | REQ-1/2/7；design 异常场景表 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | ✅ | ⚠️ | N/A | ✅ | N/A | N/A | ⚠️ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | N/A | ⚠️ reviewed with issues |
| 2 | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | REQ-1/2；design R01-R03 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 3 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | REQ-3/4/5/6/8；design R04-R07 | ✅ | ⚠️ | ✅ | N/A | ✅ | ✅ | N/A | N/A | N/A | ✅ | ✅ | ✅ | ✅ | N/A | ✅ | ⚠️ | N/A | ✅ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | N/A | ⚠️ reviewed with issues |
| 4 | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | REQ-5/6 测试覆盖；design R06/R07 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 5 | `docs/modules/todo/README.md` | 文档同步（非 Java） | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip |
| 6 | `.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/impl.md` | 文档同步（非 Java） | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip |

- 以上队列由 `git show --numstat HEAD` 展开，逐文件列出，无 glob。
- **Java Guard**: 本次包含 4 个 `.java` 文件，满足 Java 审查前提。

---

## Step 2 — Functionality (Artifact B)

| REQ | Scenario | Spec Evidence (original text/section) | Associated File | Status | Code Evidence (file/test/interface) |
|-----|----------|----------------------|----------|------|----------------------------|
| REQ-1 | R01/R02 名称为空/空白/超长返回 TODO_001 | design §5.1.3.1 R01、R02；§5.1.2 入参表 | src/main/java/com/example/todo/model/request/CreateTodoRequest.java | ✅ | `CreateTodoRequest.java:27-28`；`GlobalExceptionHandler.java:55-64,115-119` |
| REQ-2 | R03 描述超长返回 TODO_002 | design §5.1.3.1 R03；§5.1.2 入参表 | src/main/java/com/example/todo/model/request/CreateTodoRequest.java | ✅ | `CreateTodoRequest.java:32`；`GlobalExceptionHandler.java:115-119` |
| REQ-3 | R04 成功返回完整 TodoItemDTO | design §5.1.2 出参表；§5.1.3.1 R04 | src/main/java/com/example/todo/service/impl/TodoServiceImpl.java | ✅ | `TodoServiceImpl.java:60,91-103`；`TodoServiceImplTest.java:70-99` |
| REQ-4 | R05 tenantId 缺失抛出 TODO_003 | design §5.1.3.1 R05；§5.1.2 X-Tenant-Id | src/main/java/com/example/todo/service/impl/TodoServiceImpl.java | ✅ | `TodoServiceImpl.java:45-47`；`TodoServiceImplTest.java:148-160` |
| REQ-5 | R06 描述为空按 null 存储 | design §5.1.3.1 R06 | src/main/java/com/example/todo/service/impl/TodoServiceImpl.java | ✅ | `TodoServiceImpl.java:76-79`；`TodoServiceImplTest.java:104-141` |
| REQ-6 | R07 名称与描述 trim 后存储 | design §5.1.3.1 R07 | src/main/java/com/example/todo/service/impl/TodoServiceImpl.java | ✅ | `TodoServiceImpl.java:74-79`；`TodoServiceImplTest.java:125-141` |
| REQ-7 | 请求体缺失/JSON 解析失败返回 TODO_001（HTTP 200） | design §5.1.3.1 异常场景表第 1 行 | src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java | ✅ | `GlobalExceptionHandler.java:85-91` |
| REQ-8 | 单表 INSERT 使用本地事务，失败回滚 | design §5.1.3.1 事务说明 | src/main/java/com/example/todo/service/impl/TodoServiceImpl.java | ✅ | `TodoServiceImpl.java:41-43` `@Transactional(rollbackFor = Exception.class)` |

---

## Step 3 — Readability Check (Artifact C)

| ID | Check Item | Status | Notes (write `path:line` for hits) |
|----|--------|------|----------------------------|
| A1 | Source file format | ✅ | UTF-8，文件名与类名一致，无 Tab（已检查 4 个 Java 文件） |
| A2 | Source file structure/import order | ✅ | package/import/类顺序正确；无通配符 import；static/non-static 分组且 ASCII 升序 |
| A3 | Code style | ✅ | K&R 大括号、4 空格缩进、行宽 ≤120 字符、运算符空格规范 |
| A4 | Naming conventions | ✅ | 类/方法/常量/变量命名符合 UpperCamelCase/lowerCamelCase/UPPER_SNAKE_CASE；测试类 `TodoServiceImplTest` 规范 |
| A5 | Coding practices | ✅ | `@Override` 齐全；无空 catch；无 `finalize`；静态方法通过类名调用 |
| A6 | Specific element styles | ✅ | 注解修饰符顺序正确；无 C 风格数组、无重复 modifier |
| A7 | Javadoc conventions | ✅ | public 类/方法均有 Javadoc，`@param/@return` 顺序正确。**P2 备注（非 A1-A7 强制项）**：`TodoServiceImpl.java:44` 将租户校验标为 R04（应为 R05）；`TodoServiceImplTest.java:68,144` 标为 R03/R04；`docs/modules/todo/README.md:15` 标为 R04，与当前 design.md R01-R07 不一致 |

---

## Step 4 — Reliability Check (Artifact D)

### 4.1 Bug Patterns (`bug-pattern-checklist.md`)

> 预扫 `scan-all-rules.sh` 输出：
>
> ```text
> === Step 4 Rule Scan (B/M/I + A/S/G) ===
> Targets: src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java src/main/java/com/example/todo/model/request/CreateTodoRequest.java src/main/java/com/example/todo/service/impl/TodoServiceImpl.java src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java
> Engine:  ripgrep
> [P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71
> === Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned ===
> ```

| ID | Status | Notes (write `path:line` for hits; pre-scan can paste script summary) |
|----|------|--------------------------------------------------|
| B001 | N/A | N/A（未涉及该缺陷模式） |
| B002 | N/A | N/A（未涉及该缺陷模式） |
| B003 | N/A | N/A（未涉及该缺陷模式） |
| B004 | N/A | N/A（未涉及该缺陷模式） |
| B005 | N/A | N/A（未涉及该缺陷模式） |
| B006 | N/A | N/A（未涉及该缺陷模式） |
| B007 | N/A | N/A（未涉及该缺陷模式） |
| B008 | N/A | N/A（未涉及该缺陷模式） |
| B009 | N/A | N/A（未涉及该缺陷模式） |
| B010 | N/A | N/A（未涉及该缺陷模式） |
| B011 | N/A | N/A（未涉及该缺陷模式） |
| B012 | N/A | N/A（未涉及该缺陷模式） |
| B013 | N/A | N/A（未涉及该缺陷模式） |
| B014 | N/A | N/A（未涉及该缺陷模式） |
| B015 | N/A | N/A（未涉及该缺陷模式） |
| B016 | N/A | N/A（未涉及该缺陷模式） |
| B017 | N/A | N/A（未涉及该缺陷模式） |
| B018 | N/A | N/A（未涉及该缺陷模式） |
| B019 | N/A | N/A（未涉及该缺陷模式） |
| B020 | N/A | N/A（未涉及该缺陷模式） |
| B021 | N/A | N/A（未涉及该缺陷模式） |
| B022 | ✅ | ✅ DateTimeFormatter 替代 SimpleDateFormat（TodoServiceImpl.java:30） |
| B023 | N/A | N/A（未涉及该缺陷模式） |
| B024 | N/A | N/A（未涉及该缺陷模式） |
| B025 | N/A | N/A（未涉及该缺陷模式） |
| B026 | N/A | N/A（未涉及该缺陷模式） |
| B027 | N/A | N/A（未涉及该缺陷模式） |
| B028 | N/A | N/A（未涉及该缺陷模式） |
| B029 | N/A | N/A（未涉及该缺陷模式） |
| B030 | N/A | N/A（未涉及该缺陷模式） |
| B031 | N/A | N/A（未涉及该缺陷模式） |
| B032 | N/A | N/A（未涉及该缺陷模式） |
| B033 | N/A | N/A（未涉及该缺陷模式） |
| B034 | N/A | N/A（未涉及该缺陷模式） |
| B035 | N/A | N/A（未涉及该缺陷模式） |
| B036 | N/A | N/A（未涉及该缺陷模式） |
| B037 | N/A | N/A（未涉及该缺陷模式） |
| B038 | N/A | N/A（未涉及该缺陷模式） |
| B039 | N/A | N/A（未涉及该缺陷模式） |
| B040 | N/A | N/A（未涉及该缺陷模式） |
| B041 | N/A | N/A（未涉及该缺陷模式） |
| B042 | N/A | N/A（未涉及该缺陷模式） |
| B043 | N/A | N/A（未涉及该缺陷模式） |
| B044 | N/A | N/A（未涉及该缺陷模式） |
| B045 | N/A | N/A（未涉及该缺陷模式） |
| B046 | N/A | N/A（未涉及该缺陷模式） |
| B047 | N/A | N/A（未涉及该缺陷模式） |
| B048 | N/A | N/A（未涉及该缺陷模式） |
| B049 | ✅ | ✅ 时间格式使用 yyyy-MM-dd HH:mm:ss（TodoServiceImpl.java:30） |
| B050 | ✅ | ✅ 使用 24 小时制 HH，未搭配 a（TodoServiceImpl.java:30） |
| B051 | N/A | N/A（未涉及该缺陷模式） |
| B052 | ✅ | ✅ 使用 yyyy 而非 ISO week-year YYYY（TodoServiceImpl.java:30） |
| B053 | N/A | N/A（未涉及该缺陷模式） |
| B054 | N/A | N/A（未涉及该缺陷模式） |
| B055 | ✅ | ✅ when().thenReturn()/verify(mock, times(1)) 用法正确（TodoServiceImplTest.java） |
| B056 | N/A | N/A（未涉及该缺陷模式） |
| B057 | N/A | N/A（未涉及该缺陷模式） |
| B058 | N/A | N/A（未涉及该缺陷模式） |
| B059 | N/A | N/A（未涉及该缺陷模式） |
| B060 | N/A | N/A（未涉及该缺陷模式） |
| B061 | N/A | N/A（未涉及该缺陷模式） |
| B062 | N/A | N/A（未涉及该缺陷模式） |
| B063 | N/A | N/A（未涉及该缺陷模式） |
| B064 | N/A | N/A（未涉及该缺陷模式） |
| B065 | N/A | N/A（未涉及该缺陷模式） |
| B066 | N/A | N/A（未涉及该缺陷模式） |
| B067 | N/A | N/A（未涉及该缺陷模式） |
| B068 | N/A | N/A（未涉及该缺陷模式） |
| B069 | N/A | N/A（未涉及该缺陷模式） |
| B070 | N/A | N/A（未涉及该缺陷模式） |
| B071 | N/A | N/A（未涉及该缺陷模式） |
| B072 | N/A | N/A（未涉及该缺陷模式） |
| B073 | N/A | N/A（未涉及该缺陷模式） |
| B074 | N/A | N/A（未涉及该缺陷模式） |
| B075 | N/A | N/A（未涉及该缺陷模式） |
| B076 | ✅ | ✅ @Transactional 标注在 public 方法 createTodo（TodoServiceImpl.java:41-43） |
| B077 | N/A | N/A（未涉及该缺陷模式） |
| B078 | N/A | N/A（未涉及该缺陷模式） |
| B079 | ✅ | ✅ @Mock 字段未显式赋值（TodoServiceImplTest.java:59-60） |
| B080 | ✅ | ✅ 测试方法均含 assertThat/assertThatThrownBy/verify（TodoServiceImplTest.java） |
| B081 | N/A | N/A（未涉及该缺陷模式） |
| M001 | N/A | N/A（未涉及该缺陷模式） |
| M002 | N/A | N/A（未涉及该缺陷模式） |
| M003 | N/A | N/A（未涉及该缺陷模式） |
| M004 | ✅ | ✅ 无 printStackTrace（GlobalExceptionHandler.java 使用 SLF4J） |
| M005 | N/A | N/A（未涉及该缺陷模式） |
| M006 | N/A | N/A（未涉及该缺陷模式） |
| M007 | ✅ | ✅ 无空 catch |
| M008 | N/A | N/A（未涉及该缺陷模式） |
| M009 | N/A | N/A（未涉及该缺陷模式） |
| M010 | N/A | N/A（未涉及该缺陷模式） |
| M011 | N/A | N/A（未涉及该缺陷模式） |
| M012 | N/A | N/A（未涉及该缺陷模式） |
| M013 | N/A | N/A（未涉及该缺陷模式） |
| M014 | N/A | N/A（未涉及该缺陷模式） |
| M015 | N/A | N/A（未涉及该缺陷模式） |
| M016 | ⚠️ | P1 命中：TodoServiceImpl.java:71 `LocalDateTime.now()` 依赖系统默认时区（与 G14.3 同源） |
| M017 | N/A | N/A（未涉及该缺陷模式） |
| M018 | N/A | N/A（未涉及该缺陷模式） |
| M019 | N/A | N/A（未涉及该缺陷模式） |
| M020 | ✅ | ✅ @Override 注解齐全（TodoServiceImpl.java:41） |
| M021 | N/A | N/A（未涉及该缺陷模式） |
| M022 | N/A | N/A（未涉及该缺陷模式） |
| M023 | N/A | N/A（未涉及该缺陷模式） |
| M024 | N/A | N/A（未涉及该缺陷模式） |
| M025 | N/A | N/A（未涉及该缺陷模式） |
| M026 | N/A | N/A（未涉及该缺陷模式） |
| M027 | N/A | N/A（未涉及该缺陷模式） |
| I001 | ✅ | ✅ 异常测试断言 errorCode 属性（TodoServiceImplTest.java:156-158,172-174） |
| I002 | N/A | N/A（未涉及该缺陷模式） |
| I003 | N/A | N/A（未涉及该缺陷模式） |
| I004 | N/A | N/A（未涉及该缺陷模式） |
| I005 | N/A | N/A（未涉及该缺陷模式） |
| I006 | N/A | N/A（未涉及该缺陷模式） |
| I007 | N/A | N/A（未涉及该缺陷模式） |
| I008 | N/A | N/A（未涉及该缺陷模式） |
| I009 | N/A | N/A（未涉及该缺陷模式） |
| I010 | N/A | N/A（未涉及该缺陷模式） |

### 4.2 Reliability (`reliability-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| G1.1 | N/A | N/A（纯 INSERT 创建，无读后写/并发竞争） |
| G1.2 | N/A | N/A |
| G1.3 | N/A | N/A |
| G1.4 | N/A | N/A |
| G2.1 | N/A | N/A（design A06 明确重复提交视为多条记录、无需幂等键） |
| G2.2 | N/A | N/A |
| G2.3 | N/A | N/A |
| G3.1 | N/A | N/A（单库单表单条 INSERT） |
| G3.2 | ✅ | ✅ 事务仅包含本地单表 INSERT，无外部 I/O（TodoServiceImpl.java:41-43） |
| G4.1 | N/A | N/A |
| G4.2 | N/A | N/A |
| G4.3 | N/A | N/A |
| G4.4 | N/A | N/A |
| G5.1 | N/A | N/A（无 MQ） |
| G6.1 | N/A | N/A（无缓存） |
| G6.2 | N/A | N/A（无缓存） |
| G7.1 | N/A | N/A（无定时任务） |
| G7.2 | N/A | N/A（无定时任务） |
| G8.1 | ✅ | ✅ 异常路径均有日志，无吞异常（GlobalExceptionHandler.java:38-103） |
| G8.2 | ✅ | ✅ 核心路径仅依赖本地 DB，无外部 RPC |
| G8.3 | N/A | N/A |
| G8.4 | N/A | N/A |
| G8.5 | N/A | N/A |
| G8.6 | N/A | N/A |
| G8.7 | N/A | N/A |
| G9.1 | ✅ | ✅ DB 异常由 DataAccessException 统一处理（GlobalExceptionHandler.java:72-77） |
| G9.2 | ✅ | ✅ HikariCP connection-timeout 已配置（application.yml，存量） |
| G9.3 | N/A | N/A |
| G10.1 | ✅ | ✅ ApiResponse.data 错误时为 null，语义明确 |
| G10.2 | N/A | N/A |
| G10.3 | N/A | N/A |
| G11.1 | ⚠️ | P2 新增 HttpMessageNotReadableException 处理分支无单元测试（GlobalExceptionHandler.java:85-91） |
| G11.2 | ✅ | ✅ 已覆盖 null/空白描述、租户空白等边界（TodoServiceImplTest.java）；长度上限由 Bean Validation 声明 |
| G11.3 | ✅ | ✅ tenantId 空值防御校验（TodoServiceImpl.java:45-47） |
| G11.4 | N/A | N/A（无数值运算） |
| G12.1 | N/A | N/A（非资损场景） |
| G12.2 | N/A | N/A（非资损场景） |
| G13.1 | ✅ | ✅ 日志级别正确：业务校验 WARN、系统异常 ERROR、成功 INFO |
| G14.1 | N/A | N/A（无金额） |
| G14.2 | N/A | N/A（tenantId 由 Service 入参传入，取值来源为 design §4.3 约定登录上下文；本增量不解析用户输入） |
| G14.3 | ⚠️ | P1 TodoServiceImpl.java:71 LocalDateTime.now() 未指定时区 |
| G14.4 | ✅ | ✅ DateTimeFormatter 仅格式化 LocalDateTime，无跨时区显示场景（TodoServiceImpl.java:30） |
| G15.1 | N/A | N/A（本次无 DDL 变更） |
| G15.2 | N/A | N/A |
| G15.3 | N/A | N/A |
| G16.1 | N/A | N/A（监控埋点非本次增量范围） |
| G16.2 | ⚠️ | P2 解析失败日志缺少请求路径/tenantId 上下文（GlobalExceptionHandler.java:88） |
| G16.3 | ✅ | ✅ 日志级别正确 |
| G16.4 | ✅ | ✅ 无空 catch / printStackTrace |
| G17.1 | N/A | N/A（功能开关为运维配置项，非本次代码增量） |
| G17.2 | N/A | N/A |
| G17.3 | N/A | N/A |
| G18.1 | N/A | N/A |
| G18.2 | N/A | N/A |
| G18.3 | N/A | N/A |

### 4.3 Security (`security-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| S1.1 | ✅ | SQL 全部使用 #{} 参数化（TodoItemMapper.xml:9），无 ${} |
| S1.2 | N/A | N/A（无动态表名/字段/排序） |
| S1.3 | N/A | N/A（无 LIKE/IN） |
| S2.1 | N/A | N/A（纯 JSON 后端，无 HTML/JS 渲染） |
| S2.2 | N/A | N/A |
| S2.3 | N/A | N/A |
| S3.1 | N/A | N/A（无外部 URL 请求） |
| S3.2 | N/A | N/A |
| S3.3 | N/A | N/A |
| S4.1 | N/A | N/A（无命令执行） |
| S4.2 | N/A | N/A |
| S5.1 | N/A | N/A（无 XML 解析） |
| S5.2 | N/A | N/A |
| S6.1 | N/A | N/A（无自定义反序列化） |
| S6.2 | ✅ | 使用 Spring 默认 Jackson 绑定，未启用多态类型（无 @JsonTypeInfo） |
| S6.3 | N/A | N/A |
| S7.1 | N/A | N/A |
| S7.2 | N/A | N/A |
| S7.3 | N/A | N/A |
| S8.1 | N/A | N/A（认证由统一拦截器承担，design 假设 A01，本次未变） |
| S8.2 | ✅ | 创建操作使用 POST（TodoController.java:49） |
| S8.3 | N/A | N/A |
| S8.4 | N/A | N/A |
| S9.1 | ✅ | 数据库凭证通过环境变量注入，未硬编码（application.yml） |
| S9.2 | ✅ | 日志仅输出 name/tenantId，无敏感凭证 |
| S9.3 | N/A | N/A |
| S9.4 | N/A | N/A |
| S10.1 | N/A | N/A（无 Cookie/会话表单场景） |
| S10.2 | N/A | N/A（无 CORS 配置变更） |
| S10.3 | N/A | N/A（无重定向） |

---

## Step 5 — Custom Extension Check (Artifact E)

### 5.1 Custom Extension (`customized-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| U1.1 | N/A | N/A (custom rules not enabled) |
| U1.2 | N/A | N/A (custom rules not enabled) |
| U1.3 | N/A | N/A (custom rules not enabled) |
| U2.1 | N/A | N/A (custom rules not enabled) |
| U2.2 | N/A | N/A (custom rules not enabled) |
| U2.3 | N/A | N/A (custom rules not enabled) |

---

## Final Check (Anti-Omission)

- [x] Each file in the execution queue has `Step2`, `Step3`, **S1-S10 / G1-G17** columns all non-`⬜` (except skipped files);
- [x] Every REQ/Scenario in Step 2 is non-`⬜`
- [x] A1-A7 in Step 3 are all non-`⬜`
- [x] All **G/S** and **B001-B081 / M001-M027 / I001-I010** IDs in Step 4 are non-`⬜` (`N/A` allowed, with reason)
- [x] All U* IDs in Step 5 are non-`⬜` (`N/A (custom rules not enabled)` allowed)
- [x] All `❌/⚠️` are written into report, including `ID + path:line`
