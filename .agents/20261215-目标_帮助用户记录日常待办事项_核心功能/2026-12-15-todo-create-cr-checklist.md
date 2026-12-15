# Code Review Checklist

> **Change** `todo-create`（待办事项模块：新增待办事项 F01 编码实现） . **Branch/Commit** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-0789cde1-b8d1-44df-b9b9-411b2f868f0d` / `35112f7` . **Date** `2026-12-15`
>
> **AI**: Sole progress source; status only uses `⬜` `✅` `❌` `⚠️` `N/A`.
> **Completion Criteria**: All checkoff items must change from `⬜` to another status; `N/A` requires a reason.
>
> **Execution Order (mandatory)**: 已先执行 `scan-all-rules.sh`（目标：`src/main/java/com/example/todo src/test/java/com/example/todo`），输出：`[P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71`，Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned。随后由 LLM 完成脚本未覆盖项。

---

## Step 1 — Execution Queue (Artifact A)

**列说明**：Sn/Gn 列为「该文件在 Step 4 中对照 security-checklist.md S*n* / reliability-checklist.md G*n* 的扫描结论」；B/M/I 在 §4.1 按 ID 勾选。

| # | File (repository relative path) | Ownership Reason | Step2 | Step3 | G1 | G2 | G3 | G4 | G5 | G6 | G7 | G8 | G9 | G10 | G11 | G12 | G13 | G14 | G15 | G16 | G17 | S1 | S2 | S3 | S4 | S5 | S6 | S7 | S8 | S9 | S10 | Overall Status |
|---|----------------------|----------|-------|-------|----|----|----|----|----|----|----|----|----|-----|-----|-----|-----|-----|-----|-----|-----|----|----|----|----|----|----|----|----|----|-----|--------|
| 1 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | REQ-4/5/6/7/9 业务实现（事务、租户校验、R06/R07 字段规整） | ✅ | ⚠️ | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | ✅ | N/A | ✅ | ⚠️ | N/A | ✅ | ⚠️ | N/A | ⚠️ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | ⚠️ | ✅ | N/A | ⚠️ reviewed with issues |
| 2 | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | REQ-1/2/3 入参与 JSR-303 校验 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ✅ reviewed |
| 3 | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | REQ-8/10 全局异常转换（含新增 HttpMessageNotReadableException 处理） | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ✅ | ✅ | N/A | ✅ | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ⚠️ reviewed with issues |
| 4 | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | REQ-4/5/6/7 单测覆盖（含新增 R06/R07 用例） | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 5 | `docs/modules/todo/README.md` | 模块文档同步（非 Java） | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip (non-Java) |
| 6 | `.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/impl.md` | 编码实现报告（非 Java 文档） | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip | skip (non-Java) |

- 变更范围来源：任务输入 `<inputs_content>` 声明的 coding 阶段产物清单（等价于 commit `35112f7` 的变更文件）；未使用 glob 展开。
- 评审基线设计文档：`.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/design.md`（v1.0）。

---

## Step 2 — Functionality (Artifact B)

> REQ 仅来源于系分 design.md（5.1.2 接口详细设计 / 5.1.3.1 业务规则 R01–R07 / 异常场景表 / 全局约定）与 impl.md 变更声明，未虚构功能点。

| REQ | Scenario | Spec Evidence (original text/section) | Associated File | Status | Code Evidence (file/test/interface) |
|-----|----------|----------------------|----------|------|----------------------------|
| REQ-1 (R01) | Given 请求体，When name 为空/纯空白，Then 返回 TODO_001 提示"事项名称不能为空" | design.md 5.1.3.1 R01：「事项名称不能为空/纯空白 … Web 层 `@NotBlank`」 | `CreateTodoRequest.java` | ✅ | `CreateTodoRequest.java:27` `@NotBlank(message = "事项名称不能为空")`；`GlobalExceptionHandler.java:55-64` 映射 TODO_001 |
| REQ-2 (R02) | Given name 长度 > 200，Then 返回 TODO_001 提示"事项名称过长" | design.md 5.1.3.1 R02：「事项名称长度 ≤ 200 字符 … `@Size`」 | `CreateTodoRequest.java` | ✅ | `CreateTodoRequest.java:21,28` `@Size(max = 200, message = "事项名称过长")` |
| REQ-3 (R03) | Given description 长度 > 2000，Then 返回 TODO_002 提示"事项描述过长" | design.md 5.1.3.1 R03：「事项描述长度 ≤ 2000 字符」 | `CreateTodoRequest.java` | ✅ | `CreateTodoRequest.java:24,32` `@Size(max = 2000, message = "事项描述过长")`；`GlobalExceptionHandler.java:115-119` 非 name 字段映射 TODO_002 |
| REQ-4 (R04) | Given 创建成功，Then 返回完整待办事项信息（id/name/description/gmtCreate，格式 yyyy-MM-dd HH:mm:ss） | design.md 5.1.3.1 R04 + 5.1.2 出参表 | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:91-103` `convertToDTO`；测试 `TodoServiceImplTest.java:71-99` 断言 id/name/description/gmtCreate 全字段 |
| REQ-5 (R05) | Given tenantId 缺失（null/空串/空白串），Then 抛出 BusinessException(TODO_003)，且不写库 | design.md 5.1.3.1 R05：「tenant_id 必须非空，来自登录上下文」 | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:45-47` `StringUtils.hasText` 校验；测试 `TodoServiceImplTest.java:148-160` 参数化覆盖 null/""/" " 且 `verify(never())` |
| REQ-6 (R06) | Given description 为 null/纯空白，Then 按 null 入库，不做默认值填充 | design.md 5.1.3.1 R06：「描述为空时按 `null` 存储」 | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:77-79`；测试 `TodoServiceImplTest.java:105-120,126-141` |
| REQ-7 (R07) | Given name/description 含首尾空白，Then trim 后入库 | design.md 5.1.3.1 R07：「名称与描述首尾空白去除后存储」 | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:75,78`；测试 `TodoServiceImplTest.java:126-141` |
| REQ-8 | Given 请求体缺失或 JSON 解析失败，Then 返回 TODO_001（HTTP 200） | design.md 5.1.3.1 异常场景表：「捕获 `HttpMessageNotReadableException`，返回 `TODO_001`（HTTP 200）」 | `GlobalExceptionHandler.java` | ✅ | `GlobalExceptionHandler.java:85-91` 新增处理器，返回 `PARAM_NAME_INVALID` + `ResponseEntity.ok` |
| REQ-9 | Given 新增流程，Then 单表 INSERT 使用本地事务，失败回滚 | design.md 5.1.3.1 事务说明：「使用本地事务（`@Transactional`），失败自动回滚」 | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:42` `@Transactional(rollbackFor = Exception.class)`，public 方法（B076 不命中） |
| REQ-10 | Given 各类异常，Then HTTP 状态码遵循：业务校验 200 / 系统异常 500；数据库异常转 TODO_500 | design.md 全局约定「HTTP 状态码约定」+ 异常场景表 | `GlobalExceptionHandler.java` | ✅ | `GlobalExceptionHandler.java:38-47`（TODO_500→500，其余业务异常→200）、`:72-77`（DataAccessException→500/TODO_500）、`:99-104`（兜底→500） |
| REQ-11 | Given 写入影响行数不为 1，Then 抛出 TODO_500 并记录 error 日志 | impl.md「既有覆盖：影响行数不为 1」+ design.md 异常场景（数据库异常） | `TodoServiceImpl.java` | ✅ | `TodoServiceImpl.java:52-55`；测试 `TodoServiceImplTest.java:166-175` |

---

## Step 3 — Readability Check (Artifact C)

| ID | Check Item | Status | Notes (write `path:line` for hits) |
|----|--------|------|----------------------------|
| A1 | Source file format | ✅ | 文件名与顶层类名一致；UTF-8；无 Tab（4 个文件人工核查） |
| A2 | Source file structure/import order | ✅ | 无 `import *`；静态/非静态分组正确（`TodoServiceImplTest.java:3-27`）；ASCII 升序（com < jakarta < java < org） |
| A3 | Code style | ✅ | K&R  braces、4 空格缩进、行宽 ≤120、运算符两侧空格均符合 |
| A4 | Naming conventions | ✅ | 类名大驼峰、方法小驼峰、常量 UPPER_SNAKE_CASE（`MAX_NAME_LENGTH` 等）、测试类 `XxxTest` |
| A5 | Coding practices | ✅ | `@Override` 齐全（`TodoServiceImpl.java:41`、`CreateTodoRequest.java:51`）；无空 catch；无 `finalize` |
| A6 | Specific element styles | ✅ | 无数组/switch；修饰符顺序正确；`1001L` 大写 L（`TodoServiceImplTest.java:48`） |
| A7 | Javadoc conventions | ⚠️ | **P2**：注释中业务规则编号与系分不一致——`TodoServiceImpl.java:44` 注释「业务规则 R04」实际对应系分 R05（租户校验）；`TodoServiceImplTest.java:68` 注「R03」实为 R04、`:144` 注「R04」实为 R05。`docs/modules/todo/README.md` 规则表编号正确，代码注释需对齐 |

---

## Step 4 — Reliability Check (Artifact D)

> **预扫描结果（scan-all-rules.sh，52/222 规则可编程覆盖）**：
> `[P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:71`（Summary: 1 findings, P0=0, P1=1, P2=0）。
> 其余 B/M/I 由 LLM 对照 4 个变更文件逐条核查。

### 4.1 Bug Patterns (`bug-pattern-checklist.md`)

| ID | Status | Notes |
|----|------|--------------------------------------------------|
| B001 | N/A | 无字面量 parse/of 调用 |
| B002 | N/A | 无数组 equals 比较 |
| B003 | N/A | 无 `Arrays.fill` |
| B004 | N/A | 无数组 toString |
| B005 | N/A | 无 `Arrays.asList` 基本类型数组 |
| B006 | N/A | 使用 AssertJ `assertThat`，无 JUnit `assertEquals` 参数序问题 |
| B007 | N/A | 测试中无 catch Throwable/Error |
| B008 | N/A | 无线程池创建 |
| B009 | N/A | 无移位运算 |
| B010 | N/A | 无 BigDecimal |
| B011 | N/A | 无装箱类型 `==` 比较 |
| B012 | N/A | 无 Calendar 使用 |
| B013 | N/A | 无 Calendar 使用 |
| B014 | N/A | 无集合查询 |
| B015 | N/A | 无 `Collection.toArray` |
| B016 | N/A | 无 Comparable 实现 |
| B017 | N/A | 无 `this == null` |
| B018 | N/A | 无数值三元表达式 |
| B019 | N/A | 无 Money API |
| B020 | N/A | 无常量乘法溢出风险（常量均为小 int/String） |
| B021 | N/A | 无 Jedis |
| B022 | ✅ | 使用线程安全的 `DateTimeFormatter`（`TodoServiceImpl.java:30`），未用 `SimpleDateFormat` |
| B023 | ✅ | 异常实例均 `throw`（`TodoServiceImpl.java:46,54`） |
| B024 | N/A | 无 Thread 创建 |
| B025 | N/A | 无双大括号初始化 |
| B026 | N/A | 无 `equals(null)` |
| B027 | N/A | 未重写 equals |
| B028 | N/A | 无 commons-httpclient DateUtil |
| B029 | ✅ | setter 赋值字段正确（`CreateTodoRequest.java:39-49`） |
| B030 | N/A | 无浮点 `==` 比较 |
| B031 | N/A | 无 `String.format` |
| B032 | N/A | 无注解 getClass |
| B033 | N/A | 无 Unsafe |
| B034 | N/A | 无 Hashtable |
| B035 | N/A | 无恒同二元表达式 |
| B036 | N/A | 无 IdentityHashMap |
| B037 | N/A | 无可变参数条件表达式 |
| B038 | N/A | 无递归 |
| B039 | N/A | 无 `indexOf` |
| B040 | N/A | 无 `isInstance` |
| B041 | N/A | 无手工 JDBC 连接管理（MyBatis + 连接池托管） |
| B042 | N/A | 使用 JUnit 5，非 JUnit3 |
| B043 | N/A | 无内部类测试方法 |
| B044 | N/A | 纯 JUnit 5（`@ExtendWith(MockitoExtension.class)`） |
| B045 | N/A | 无锁 |
| B046 | N/A | 无循环 |
| B047 | N/A | 无数值比较方法 |
| B048 | N/A | 无 `Math.round` |
| B049 | ✅ | 日期格式为 `yyyy-MM-dd HH:mm:ss`（`TodoServiceImpl.java:30`），未误用 `DD` |
| B050 | ✅ | 使用 24 小时制 `HH` 且未配 `a` |
| B051 | N/A | 无 `Boolean.getBoolean` |
| B052 | ✅ | 使用 `yyyy` 未误用 `YYYY` |
| B053 | N/A | 测试使用 `assertThatThrownBy`，无 try/catch 缺 fail |
| B054 | N/A | 无 EqualsTester |
| B055 | ✅ | `when(...).thenReturn/thenAnswer/thenThrow` 使用正确；`verify` 无嵌套调用（`TodoServiceImplTest.java:74-78,85,159`） |
| B056 | N/A | 无 `Arrays.asList` 修改 |
| B057 | N/A | 无增强 for 循环修改集合 |
| B058 | N/A | 无集合自参方法调用 |
| B059 | N/A | 无 `Collections.nCopies` |
| B060 | N/A | 无 null 三元拆箱 |
| B061 | N/A | 无 BASE64Encoder |
| B062 | N/A | 无 ClassLoader 强转 |
| B063 | N/A | 已使用 `jakarta.validation`（`CreateTodoRequest.java:3-4`），无被移除的 javax.xml |
| B064 | N/A | 无 Optional `==` |
| B065 | N/A | 无 POJO 自赋值 |
| B066 | N/A | 无 `Math.random` |
| B067 | N/A | 无 `Random.nextInt` 取模 |
| B068 | N/A | 无自赋值 |
| B069 | N/A | 无 compareTo |
| B070 | N/A | 无自身 equals |
| B071 | N/A | 无 `size() >= 0` |
| B072 | N/A | 无 Stream.toString |
| B073 | N/A | 无 StringBuilder char 构造 |
| B074 | N/A | 无 `substring(0)` |
| B075 | N/A | 无 for 循环 |
| B076 | ✅ | `@Transactional` 标注在 public 方法上（`TodoServiceImpl.java:42-43`），Spring AOP 生效 |
| B077 | N/A | 测试无 catch Throwable |
| B078 | N/A | 断言均比较不同对象 |
| B079 | ✅ | `@Mock` 字段未显式赋值（`TodoServiceImplTest.java:59-63`） |
| B080 | ✅ | 每个测试方法均含 assertThat/verify 断言 |
| B081 | N/A | 无集合原地修改未使用 |
| M001 | N/A | 无重复条件检查 |
| M002 | N/A | 无 instanceof |
| M003 | N/A | 无装箱构造器 |
| M004 | ✅ | 无 `printStackTrace`，异常均经 SLF4J 记录 |
| M005 | N/A | 无内部类 |
| M006 | N/A | 无编译期可判定布尔表达式 |
| M007 | N/A | 无空 catch |
| M008 | N/A | 未重写 equals |
| M009 | N/A | 无跨类型 equals（`TodoErrorCode.SYSTEM_ERROR.equals(...)` 同为 String） |
| M010 | N/A | 无位运算 |
| M011 | N/A | 无 switch |
| M012 | N/A | 无 finally return/throw |
| M013 | N/A | 无强转运算 |
| M014 | N/A | 无枚举 getClass |
| M015 | N/A | 无继承隐藏字段 |
| M016 | ❌ | **P1**：`TodoServiceImpl.java:71` `LocalDateTime.now()` 依赖系统默认时区，未显式指定 ZoneId（脚本预扫描命中）；关联 G14.3/G14.4 |
| M017 | N/A | 测试方法均有 `@Test`/`@ParameterizedTest` |
| M018 | N/A | 无锁 |
| M019 | N/A | 无枚举 switch |
| M020 | ✅ | `TodoServiceImpl.java:41`、`CreateTodoRequest.java:51` 均已加 `@Override` |
| M021 | N/A | 未定义 equals |
| M022 | N/A | 无 Optional |
| M023 | ✅ | `CreateTodoRequest` 已重写 `toString()`（`:51-54`） |
| M024 | N/A | 无 Optional |
| M025 | N/A | 无 final 类 protected 成员 |
| M026 | ✅ | `@Mock` 字段非 static（`TodoServiceImplTest.java:59-60`） |
| M027 | N/A | 无 ThreadLocal |
| I001 | ✅ | 异常断言校验到 `errorCode` 字段级（`TodoServiceImplTest.java:158,174`） |
| I002 | N/A | 无 `@DoNotMock` 类 |
| I003 | N/A | 无 `@AutoValue` 类 |
| I004 | ✅ | 使用 `LocalDateTime`，未用 `java.util.Date` |
| I005 | N/A | JUnit 5 环境 |
| I006 | N/A | JUnit 5 环境，无 setUp |
| I007 | N/A | JUnit 5 环境，无 tearDown |
| I008 | N/A | 无 TestNG dataProvider |
| I009 | ✅ | 测试方法均为有效单测方法（统计项） |
| I010 | ✅ | 单测为纯 Mockito 测试，未启动 Spring 容器 |

### 4.2 Reliability (`reliability-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| G1.1 | N/A | 纯 INSERT 创建，无读-改-写（系分 5.1.3.1 并发控制结论） |
| G1.2 | N/A | 无锁场景 |
| G1.3 | N/A | 无乐观锁 |
| G1.4 | N/A | 无多资源锁 |
| G2.1 | N/A | 系分 5.1.3.1 明确结论：「无并发风险 … 同一用户重复提交按 A06 视为多条独立记录。无需幂等键」——设计豁免 |
| G2.2 | N/A | 无重试/MQ 场景 |
| G2.3 | N/A | 无幂等键约定 |
| G3.1 | N/A | 单库单表本地事务，无分布式事务 |
| G3.2 | ✅ | `@Transactional` 方法内仅含 DB 写入，无 RPC/MQ/文件等外部 I/O（`TodoServiceImpl.java:42-61`） |
| G4.1 | N/A | 本变更文件无 SQL；业务逻辑在 Java 代码 |
| G4.2 | N/A | 本变更文件无 SQL（Mapper XML 未变更） |
| G4.3 | N/A | 无查询接口 |
| G5.1 | N/A | 无 MQ |
| G6.1 | N/A | 无缓存（系分 3. 缓存/MQ 明确不适用） |
| G6.2 | N/A | 无缓存 |
| G7.1 | N/A | 无定时任务 |
| G7.2 | N/A | 无定时任务 |
| G8.1 | ✅ | 异常路径均转换为业务异常或兜底 TODO_500，无仅记日志继续执行（`TodoServiceImpl.java:52-55`、`GlobalExceptionHandler.java:99-104`） |
| G8.2 | N/A | 核心路径仅依赖 MySQL，无外部强弱依赖 |
| G8.3 | N/A | 无手工资源管理（连接由 MyBatis/连接池托管） |
| G8.4 | N/A | 无线程池/定时任务 |
| G8.5 | N/A | 无 ThreadLocal |
| G8.6 | N/A | 无 `Executors` 默认线程池 |
| G9.1 | N/A | 无外部 HTTP/RPC 调用 |
| G9.2 | N/A | 无外部调用（DB 超时由连接池配置承担，见系分 6.1） |
| G9.3 | N/A | 无重试 |
| G10.1 | ✅ | 失败时 `data=null` 且由 `code/msg` 承载语义，成功/失败可通过 code 区分，无 null 二义性 |
| G10.2 | N/A | 纯新增接口，无契约变更 |
| G11.1 | ✅ | 新逻辑（R06/R07、HttpMessageNotReadable 处理、@Transactional）均有对应单测且含断言/verify |
| G11.2 | ✅ | 边界覆盖：null/空/空白租户、null/空白描述、trim、影响行数 0、DB 异常传播 |
| G11.3 | ⚠️ | **P2**：`TodoServiceImpl.java:75` `request.getName().trim()` 依赖 Web 层已完成 `@NotBlank` 校验的契约；若 Service 被绕过 Web 层直接调用且 name 为 null 将抛 NPE（由全局兜底转 TODO_500）。系分明确 R01 校验在 Web 层，故不判 P0；建议补充防御性说明或校验 |
| G11.4 | N/A | 无金额/数值运算 |
| G12.1 | N/A | 非资金场景 |
| G12.2 | N/A | 非资金场景 |
| G13.1 | ✅ | 日志级别正确：业务校验 WARN、系统异常 ERROR、成功 INFO（`GlobalExceptionHandler.java:40,45,62`、`TodoServiceImpl.java:53,58`） |
| G14.1 | N/A | 无金额 |
| G14.2 | ⚠️ | **P1**：租户 ID 来自请求头 `X-Tenant-Id` 透传（`TodoController.java:34,50`，用户可控输入），系分假设 A01 状态为「待确认」。当前仅创建接口，影响限于数据归属错乱；接入统一认证拦截器前不得上线查询类接口（水平越权风险） |
| G14.3 | ⚠️ | **P1**：`LocalDateTime.now()`（`TodoServiceImpl.java:71`）依赖服务器默认时区，多地域/容器时区配置不一致时落库时间漂移；关联 M016 |
| G14.4 | ⚠️ | **P1**：`DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")`（`TodoServiceImpl.java:30`）未显式指定时区，与 M016 同一问题域 |
| G15.1 | ✅ | 本期仅新增表 `todo_item`，无存量表变更（系分 8.1 兼容性检查 Pass） |
| G15.2 | N/A | 无新旧接口并存 |
| G15.3 | N/A | 无不兼容逻辑 |
| G16.1 | ⚠️ | **P2**：核心路径仅有日志，无调用量/成功率/耗时指标埋点；系分 7.1 规划的 AOP/监控平台埋点不在本次代码范围，建议后续补齐 |
| G16.2 | ✅ | 异常日志含 errorCode/tenantId/字段名等可追溯上下文 |
| G16.3 | ✅ | 日志级别使用正确（见 G13.1） |
| G16.4 | ✅ | 无空 catch、无 `printStackTrace` |
| G17.1 | N/A | 功能开关为系分 7.3 应急方案（配置中心），不在本期代码范围 |
| G17.2 | N/A | 无降级通道需求（单依赖 DB） |
| G17.3 | N/A | 无存量数据变更 |

### 4.3 Security (`security-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| S1.1 | ✅ | 本变更文件无 SQL；Mapper 层使用 MyBatis `#{}` 参数化（系分 6.4.3.2 强制约定，Mapper XML 未变更） |
| S1.2 | N/A | 无 order by/动态表名 |
| S1.3 | N/A | 无 like/in 查询 |
| S2.1 | N/A | 无 HTML/JS 输出渲染（纯 JSON API） |
| S2.2 | N/A | 无富文本 |
| S2.3 | N/A | 无模板引擎 |
| S3.1 | N/A | 无外部 URL 请求 |
| S3.2 | N/A | 无重定向 |
| S3.3 | N/A | 无外部请求 |
| S4.1 | N/A | 无系统命令调用 |
| S4.2 | N/A | 无文件操作 |
| S5.1 | N/A | 无 XML 解析（JSON 接口；MyBatis XML 不涉外部实体输入） |
| S5.2 | N/A | 无 XPath |
| S6.1 | N/A | JSON 反序列化由 Spring 托管，目标为受信内部 DTO |
| S6.2 | ✅ | `CreateTodoRequest` 无 `@JsonTypeInfo` 多态反序列化 |
| S6.3 | N/A | 无敏感字段 |
| S7.1 | N/A | 无文件上传下载 |
| S7.2 | N/A | 无路径操作 |
| S7.3 | N/A | 无文件存储 |
| S8.1 | ⚠️ | **P1**：登录态校验依赖系分假设 A01（统一认证拦截器，本期未实现）；`X-Tenant-Id` 为用户可控请求头，存在租户伪造风险（同 G14.2，合并跟踪） |
| S8.2 | ✅ | 创建接口使用 POST（`TodoController.java:49-50`），非 GET |
| S8.3 | N/A | 自增 ID 仅作创建返回，本期无按 ID 查询接口，不构成可预测遍历面 |
| S8.4 | N/A | 无 Cookie 会话 |
| S9.1 | ✅ | 无硬编码密钥/凭证 |
| S9.2 | ✅ | 日志仅含 errorCode/tenantId/字段名/事项 id，无密码/令牌等敏感信息（`TodoServiceImpl.java:53,58`、`GlobalExceptionHandler.java` 各日志点） |
| S9.3 | N/A | HTTPS 由网关/部署层承担（系分 6.4） |
| S9.4 | N/A | 无随机数使用 |
| S10.1 | N/A | 内部 oneapi + 统一认证前提，无 Cookie 会话 CSRF 面 |
| S10.2 | N/A | 无 CORS 配置变更 |
| S10.3 | N/A | 无 URL 重定向 |

---

## Step 5 — Custom Extension Check (Artifact E)

### 5.1 Custom Extension (`customized-checklist.md`)

N/A (custom rules not enabled) — `customized-checklist.md` 仅含示例项（U1.1 为 Example item，U2 为空表），项目未启用自定义规则。

---

## Final Check (Anti-Omission)

- [x] 执行队列中每个文件的 `Step2`、`Step3`、S1-S10 / G1-G17 列均已非 `⬜`（skip 文件除外：README.md / impl.md 为非 Java 文档）
- [x] Step 2 每个 REQ/Scenario 均非 `⬜`（REQ-1 ~ REQ-11 全部 ✅）
- [x] Step 3 A1-A7 均非 `⬜`（A7 ⚠️ 已记录 path:line）
- [x] Step 4 全部 G/S 与 B001-B081 / M001-M027 / I001-I010 ID 均非 `⬜`（N/A 均已注明原因）
- [x] Step 5 U* 均非 `⬜`（N/A custom rules not enabled）
- [x] 所有 `❌/⚠️` 已写入报告并含 `ID + path:line`：M016（❌）、A7、G11.3、G14.2/S8.1、G14.3、G14.4、G16.1（⚠️）
