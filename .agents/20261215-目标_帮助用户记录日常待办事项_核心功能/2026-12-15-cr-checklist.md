# Code Review Checklist

> **Change** 待办事项新增待办事项（coding round 1 评审修订） · **Branch/Commit** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-b0b3b72f-815a-481f-a92f-27d00a6ac76d` / `bcef703` · **Date** 2026-12-15
>
> **AI**：本文件为评审进度唯一来源；状态仅使用 `⬜` `✅` `❌` `⚠️` `N/A`。
> **执行顺序**：已先运行 `scan-all-rules.sh`（见 Step 4.0），再由 LLM 完成脚本未覆盖项与复核。
> **形态**：增量评审（3 个 `.java` 文件 + 1 个非 Java 文档），基线为 `design.md` v1.1。

---

## Step 1 — Execution Queue (Artifact A)

| # | File (repository relative path) | Ownership Reason | Step2 | Step3 | G1 | G2 | G3 | G4 | G5 | G6 | G7 | G8 | G9 | G10 | G11 | G12 | G13 | G14 | G15 | G16 | G17 | S1 | S2 | S3 | S4 | S5 | S6 | S7 | S8 | S9 | S10 | Overall Status |
|---|----------------------|----------|-------|-------|----|----|----|----|----|----|----|----|----|-----|----|----|----|----|----|----|----|----|----|----|----|-----|-----|-----|-----|-----|-----|--------|
| 1 | `src/main/java/com/example/todo/common/constant/TodoErrorCode.java` | REQ-1（错误码常量对齐系分） | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | ✅ | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 2 | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | REQ-1（常量引用同步）、REQ-5（校验错误码映射） | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | ✅ | N/A | N/A | ✅ | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | N/A | ✅ reviewed |
| 3 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | REQ-2/REQ-3/REQ-4（租户校验、DTO 转换、显式业务时区） | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ✅ | ✅ | ✅ | N/A | ✅ | ✅ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ✅ reviewed |
| skip | `docs/modules/todo/README.md` | 非 Java 文档，skip（已人工核对 R04/R05 与系分一致） | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip |

---

## Step 2 — Functionality (Artifact B)

| REQ | Scenario | Spec Evidence (original text/section) | Associated File | Status | Code Evidence (file/test/interface) |
|-----|----------|----------------------|----------|------|----------------------------|
| REQ-1 | 错误码常量 SUCCESS/NAME_INVALID/DESCRIPTION_INVALID/TENANT_INFO_MISSING/SYSTEM_ERROR 与系分一致 | design §5.1.1.x 错误码常量表 | `TodoErrorCode.java` | ✅ | `TodoErrorCode.java:14-26`；全仓检索无旧常量名残留 |
| REQ-1 | name 校验失败→TODO_001，description 校验失败→TODO_002 | design §5.1.2 Error Codes、§5.1.3 R01–R03 | `GlobalExceptionHandler.java` | ✅ | `GlobalExceptionHandler.java:100-104` |
| REQ-2 | tenantId 空/空白抛出 BusinessException(TODO_003)，不落库 | design §5.1.3 R04、§5.1.2 错误码表 | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:46-49`；`TodoServiceImplTest#should_throwBusinessException_when_tenantIdIsBlank` |
| REQ-3 | 成功返回 id/name/description/gmtCreate（yyyy-MM-dd HH:mm:ss） | design §5.1.2 Output Parameters、§5.1.3 R05 | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:62,89-101`；影响行数 !=1 抛 TODO_500（`:53-57`） |
| REQ-4 | 时间字段由代码维护，统一使用 Asia/Shanghai 业务时区 | design §5.1.1.1 设计说明；`application.yml:10,19-20` | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:32-33,73,78-79,98-99`（修复 M016/G14.3） |
| REQ-5 | R01–R03 参数校验（回归核对） | design §5.1.2 Input Parameters、§5.1.3 R01–R03 | `GlobalExceptionHandler.java`（关联 `CreateTodoRequest.java`） | ✅ | `CreateTodoRequest.java:27-32`；`GlobalExceptionHandler.java:54-63` |
| REQ-6 | README 业务规则编号与系分一致（非 Java） | design §5.1.3 R04/R05、§4.3 S01 | `docs/modules/todo/README.md` | ✅ | 文档 diff R04/R05 顺序对齐，移除过期偏差记录（skip） |

---

## Step 3 — Readability Check (Artifact C)

| ID | Check Item | Status | Notes (write `path:line` for hits) |
|----|--------|------|----------------------------|
| A1 | Source file format | ✅ | UTF-8、无 Tab、文件名=类名（全量核对 3 个 Java 文件） |
| A2 | Source file structure/import order | ✅ | package→import→类结构正确；无通配符 import；import 按 ASCII 升序（`TodoServiceImpl.java:10-12` `LocalDateTime`→`ZoneId`→`format.DateTimeFormatter`） |
| A3 | Code style | ✅ | K&R 大括号；4 空格缩进；全量行宽 ≤120 字符（脚本核对无超长行）；成员间空行 |
| A4 | Naming conventions | ✅ | 类 UpperCamelCase、方法/变量 lowerCamelCase、常量 `BUSINESS_ZONE`/`NAME_INVALID`/`DESCRIPTION_INVALID` 为 UPPER_SNAKE_CASE |
| A5 | Coding practices | ✅ | `@Override` 存在（`TodoServiceImpl.java:44`）；无空 catch；静态方法按类名调用 |
| A6 | Specific element styles | ✅ | 无数组声明/switch/特殊修饰符问题 |
| A7 | Javadoc conventions | ✅ | public 类与方法 Javadoc 完整；新增常量含注释（`TodoServiceImpl.java:32`）；`@Override` 方法可省略 |

---

## Step 4 — Reliability Check (Artifact D)

### 4.0 Automated Pre-scan (`scan-all-rules.sh`)

Targets: 3 个变更 Java 文件。完整终端输出：

```text
=== Step 4 Rule Scan (B/M/I + A/S/G) ===
Targets: src/main/java/com/example/todo/common/constant/TodoErrorCode.java src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java src/main/java/com/example/todo/service/impl/TodoServiceImpl.java
Engine:  ripgrep


=== No findings. 52/222 rules scanned ===
```

上轮命中 `[P1] M016 — JavaTimeDefaultTimeZone` 本轮已修复，复扫无命中；全仓检索无 `LocalDateTime.now()` 残留。

### 4.1 Bug Patterns (`bug-pattern-checklist.md`)

> 逐条核对 120 条规则；未命中项记为 N/A（变更文件无对应代码模式）。预扫 52/222 无命中，LLM 补充核对其余规则。

| ID | Status | Notes |
|----|------|------|
| B001–B021 | N/A | 无对应代码模式（无 parse 常量/数组/线程池/BigDecimal/Calendar/集合/锁等） |
| B022 | ✅ | 使用 `DateTimeFormatter`（`TodoServiceImpl.java:30`），非 `SimpleDateFormat` |
| B023–B028 | N/A | 无对应代码模式（无异常实例未抛/线程/双括号初始化/equals 误用/日期工具） |
| B029 | ✅ | setter 赋值字段正确（复核 `TodoItemDO`/`TodoItemDTO`/`CreateTodoRequest`） |
| B030–B048 | N/A | 无对应代码模式（无浮点比较/格式化占位/哈希/循环/JDBC 连接等） |
| B049 | ✅ | 日期格式使用 `yyyy-MM-dd HH:mm:ss`（`TodoServiceImpl.java:30`），非 `DD` |
| B050 | ✅ | 使用 24 小时 `HH`，未与 `a` 混用 |
| B051 | N/A | 无系统属性读取 |
| B052 | ✅ | 使用 `yyyy`，非 ISO 周历年 `YYYY` |
| B053–B081 | N/A | 无对应代码模式（测试相关规则经核对：`TodoServiceImplTest` 使用 AssertJ `assertThatThrownBy`/Mockito `verify`，无 B055/B078/B080 命中；B080 ✅ 断言存在） |
| M001–M003 | N/A | 无对应代码模式（无重复条件/instanceof/包装类构造器） |
| M004 | ✅ | 无 `printStackTrace()`，异常统一走 LOGGER（`GlobalExceptionHandler.java:39,44,61,73,86`） |
| M005 | N/A | 无内部类 |
| M006–M006 | N/A | 无复杂布尔常量 |
| M007 | ✅ | 无空 catch（代码无 catch 块） |
| M008–M015 | N/A | 无对应代码模式（无 equals/hashCode/位运算/switch finally 等） |
| M016 | ✅ | 已修复：`LocalDateTime.now(BUSINESS_ZONE)`（`TodoServiceImpl.java:73`），显式 `Asia/Shanghai` |
| M017–M019 | N/A | 无对应测试/锁/枚举 switch |
| M020 | ✅ | `@Override` 存在（`TodoServiceImpl.java:44`） |
| M021–M027 | N/A | 无对应代码模式（无 equals 重载/Optional/toString/ThreadLocal 等） |
| I001 | ✅ | 单测断言异常类型与 `errorCode` 字段（`TodoServiceImplTest#should_throwBusinessException_when_tenantIdIsBlank`） |
| I002–I003 | N/A | 无 `@DoNotMock`/`@AutoValue` |
| I004 | ✅ | 无 `java.util.Date` 使用 |
| I005–I010 | N/A | 非 JUnit3/容器测试场景 |

### 4.2 Reliability (`reliability-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| G1.1 | N/A | 无读后写/并发场景（单条 INSERT） |
| G1.2 | N/A | 无加锁写 |
| G1.3 | N/A | 无乐观锁 |
| G1.4 | N/A | 无多资源锁顺序 |
| G2.1 | N/A | 上轮已记录 P2（幂等键），本轮未涉及 |
| G2.2 | N/A | 无重试/定时任务/MQ 重投 |
| G2.3 | N/A | 无幂等键 |
| G3.1 | N/A | 单库单表，无分布式事务 |
| G3.2 | N/A | 无 `@Transactional` |
| G4.1 | N/A | 仅简单 INSERT，无复杂 SQL |
| G4.2 | N/A | 索引列无函数/隐式转换 |
| G4.3 | N/A | 无列表查询 |
| G4.4 | N/A | 无列表查询 |
| G5.1 | N/A | 无 MQ |
| G6.1 | N/A | 无缓存 |
| G6.2 | N/A | 无缓存双写 |
| G7.1 | N/A | 无调度任务 |
| G7.2 | N/A | 无调度任务 |
| G8.1 | ✅ | 异常路径均有日志或抛出，不吞异常（`GlobalExceptionHandler.java:36-89`） |
| G8.2 | ✅ | 仅依赖 MySQL；Hikari `connection-timeout: 3000`（`application.yml:16`） |
| G8.3 | N/A | 无 I/O 流/连接/锁手工管理 |
| G8.4 | N/A | 无自定义线程池 |
| G8.5 | N/A | 无 ThreadLocal |
| G8.6 | N/A | 无 Executors 线程池 |
| G8.7 | N/A | 无对应场景 |
| G9.1 | ✅ | `DataAccessException` 统一捕获转 TODO_500（`GlobalExceptionHandler.java:71-76`） |
| G9.2 | ✅ | Hikari `connection-timeout: 3000`（`application.yml:16`） |
| G9.3 | N/A | 无重试逻辑 |
| G10.1 | ✅ | `ApiResponse` 错误时 data=null，语义清晰 |
| G10.2 | N/A | 首版接口，无版本兼容需求 |
| G11.1 | ✅ | `TodoServiceImplTest` 存在且含断言 |
| G11.2 | ✅ | 覆盖正常/边界/异常路径；上轮 P2 控制器切片测试建议未在本轮变更范围 |
| G11.3 | ✅ | tenantId 空值防御校验（`TodoServiceImpl.java:46-49`） |
| G11.4 | N/A | 无数值运算 |
| G12.1 | N/A | 非资损场景 |
| G12.2 | N/A | 非资损场景 |
| G13.1 | ✅ | 业务异常 WARN、系统异常 ERROR、成功 INFO（`GlobalExceptionHandler.java:39-44`、`TodoServiceImpl.java:55,59-60`） |
| G14.1 | N/A | 无金额 |
| G14.2 | ✅ | 租户 ID 取值符合系分 A05（`X-Tenant-Id` 透传、缺失 TODO_003）；残留风险已在系分 §6.4.2.3 说明（接入认证拦截器后替换），TodoServiceImpl 已校验 tenantId 非空 |
| G14.3 | ✅ | 本轮修复：`LocalDateTime.now(BUSINESS_ZONE)`，`Asia/Shanghai` 与 `application.yml:10,19-20` 一致（`TodoServiceImpl.java:32-33,73`） |
| G14.4 | ✅ | `LocalDateTime` 不含时区信息，由 `BUSINESS_ZONE` 生成后同格式输出（`TodoServiceImpl.java:30,98-99`） |
| G15.1 | N/A | 首版新表全新接口 |
| G15.2 | N/A | 无新旧接口并存 |
| G15.3 | N/A | 无灰度兼容逻辑 |
| G16.1 | N/A | 上轮已记录 P2（监控埋点），本轮未涉及 |
| G16.2 | ✅ | 异常日志含 errorCode/message/tenantId/affectedRows（`TodoServiceImpl.java:55`、`GlobalExceptionHandler.java:39,61,73`）；上轮 P2 参数校验日志上下文建议未在本轮范围 |
| G16.3 | ✅ | 日志级别正确 |
| G16.4 | ✅ | 无空 catch / printStackTrace |
| G17.1 | N/A | 系分 §7.3 已规划；上轮 P2 记录，本轮未涉及 |
| G17.2 | N/A | 同上 |
| G17.3 | N/A | 同上 |
| G18.1 | N/A | 无安全加固新增项 |
| G18.2 | N/A | 无安全加固新增项 |
| G18.3 | N/A | 无安全加固新增项 |

### 4.3 Security (`security-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| S1.1 | ✅ | SQL 预编译 `#{}`（`TodoItemMapper.xml:9`，本轮未改，回归核对） |
| S1.2 | N/A | 无动态排序/表名 |
| S1.3 | N/A | 无 LIKE/IN |
| S2.1 | N/A | API 纯 JSON，无 HTML 渲染 |
| S2.2 | N/A | 无富文本 |
| S2.3 | N/A | 无模板引擎 |
| S3.1 | N/A | 无外部 URL 请求 |
| S3.2 | N/A | 无重定向 |
| S3.3 | N/A | 无外部 URL 请求 |
| S4.1 | N/A | 无命令执行 |
| S4.2 | N/A | 无文件操作 |
| S5.1 | N/A | 无 XML 解析 |
| S5.2 | N/A | 无 XPath |
| S6.1 | N/A | 无自定义反序列化 |
| S6.2 | N/A | 无多态反序列化 |
| S6.3 | N/A | 无敏感字段 |
| S7.1 | N/A | 无文件上传 |
| S7.2 | N/A | 无文件路径处理 |
| S7.3 | N/A | 无文件存储 |
| S8.1 | ✅ | 本期无认证为系分假设 A01/A05 明确接受；租户由请求头透传并做缺失校验 |
| S8.2 | ✅ | 创建使用 POST（`TodoController.java:49`，未改） |
| S8.3 | N/A | 自增 ID 上轮已记录 P2，本轮未涉及 |
| S8.4 | N/A | 无 Cookie |
| S9.1 | ✅ | DB 凭证环境变量注入（`application.yml:10-12`，未改） |
| S9.2 | ✅ | 日志仅输出 name/tenantId/id/affectedRows，无敏感信息 |
| S9.3 | N/A | 内部服务，无额外加密要求 |
| S9.4 | N/A | 无随机数 |
| S10.1 | N/A | 无 CSRF 场景（内部 API，无 Cookie 会话） |
| S10.2 | N/A | 无 CORS 配置 |
| S10.3 | N/A | 无 URL 跳转 |

---

## Step 5 — Custom Extension Check (Artifact E)

### 5.1 Custom Extension (`customized-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| U1.1 | N/A | 未启用自定义规则（`customized-checklist.md` 仅含示例项） |
| U1.2 | N/A | 未启用自定义规则 |
| U1.3 | N/A | 未启用自定义规则 |
| U2.1 | N/A | 未启用自定义规则 |
| U2.2 | N/A | 未启用自定义规则 |
| U2.3 | N/A | 未启用自定义规则 |

---

## Final Check (Anti-Omission)

- [x] 执行队列每文件的 `Step2`、`Step3`、`S1-S10/G1-G17` 列均非 `⬜`（非 Java 文件 skip）
- [x] Step 2 全部 REQ/Scenario 非 `⬜`
- [x] Step 3 A1–A7 全部非 `⬜`
- [x] Step 4 全部 G/S 与 B001–B081 / M001–M027 / I001–I010 非 `⬜`（N/A 已注明原因）
- [x] Step 5 全部 U* 非 `⬜`
- [x] 所有 `❌/⚠️` 已写入报告；本轮无 `❌/⚠️`
