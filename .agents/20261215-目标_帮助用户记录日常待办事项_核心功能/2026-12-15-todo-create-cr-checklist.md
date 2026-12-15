# Code Review Checklist

> **Change** 待办事项核心功能-新增待办事项（20261215） · **Branch/Commit** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-e2da8e94-ccc8-4498-aeb7-5463c4e4fc95` / `fb725da`（实现文件来自 `7b93c07`） · **Date** 2026-12-15
>
> **AI**: Sole progress source; status only uses `⬜` `✅` `❌` `⚠️` `N/A`.
> **Execution Order (mandatory)**: 已先执行 `scan-all-rules.sh`（输出见 Step 4 备注），再由 LLM 完成 Step 2-5 脚本未覆盖项与复查。

---

## Step 1 — Execution Queue (Artifact A)

| # | File (repository relative path) | Ownership Reason | Step2 | Step3 | G1 | G2 | G3 | G4 | G5 | G6 | G7 | G8 | G9 | G10 | G11 | G12 | G13 | G14 | G15 | G16 | G17 | S1 | S2 | S3 | S4 | S5 | S6 | S7 | S8 | S9 | S10 | Overall Status |
|---|--------------------------------|------------------|-------|-------|----|----|----|----|----|----|----|----|----|-----|-----|-----|-----|-----|-----|-----|-----|----|----|----|----|----|----|----|----|----|-----|--------|
| 1 | `src/main/java/com/example/todo/TodoApplication.java` | REQ-F01 启动类/@MapperScan | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 2 | `src/main/java/com/example/todo/common/ApiResponse.java` | REQ-F01 统一出参 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ✅ reviewed |
| 3 | `src/main/java/com/example/todo/common/constant/TodoErrorCode.java` | REQ-F01 错误码契约 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ✅ reviewed |
| 4 | `src/main/java/com/example/todo/common/exception/BusinessException.java` | REQ-F01 业务异常载体 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 5 | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | REQ-F01 错误码/HTTP 状态映射 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | ⚠️ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ⚠️ reviewed with issues |
| 6 | `src/main/java/com/example/todo/controller/TodoController.java` | REQ-F01 W01 接口入口 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | ⚠️ | N/A | ✅ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | ⚠️ | ✅ | N/A | ⚠️ reviewed with issues |
| 7 | `src/main/java/com/example/todo/dao/entity/TodoItemDO.java` | REQ-F01 表 todo_item 映射 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 8 | `src/main/java/com/example/todo/dao/mapper/TodoItemMapper.java` | REQ-F01 持久化接口 S02 | ✅ | ✅ | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 9 | `src/main/java/com/example/todo/model/dto/TodoItemDTO.java` | REQ-F01 出参结构 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ✅ reviewed |
| 10 | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | REQ-F01 R01/R02 入参校验 | ✅ | ⚠️ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ⚠️ reviewed with issues |
| 11 | `src/main/java/com/example/todo/service/TodoService.java` | REQ-F01 S01 服务接口 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ reviewed |
| 12 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | REQ-F01 R03/R04 业务规则 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | N/A | ✅ | N/A | N/A | ⚠️ | N/A | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ✅ | N/A | ⚠️ reviewed with issues |
| 13 | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | REQ-F01 单元测试 | ✅ | ✅ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ⚠️ | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | N/A | ⚠️ reviewed with issues |
| skip | `src/main/resources/mapper/TodoItemMapper.xml` | 非 Java（Mapper XML，SQL 参数化核对见 S1.1） | skip | skip | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | skip（已在 S1.1 核对） |
| skip | `src/main/resources/application.yml` | 非 Java（配置，凭证注入核对见 S9.1） | skip | skip | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | skip（已在 S9.1 核对） |
| skip | `src/test/resources/application-test.yml`、`src/test/resources/schema.sql`、`pom.xml`、`docs/**` | 非 Java | skip | skip | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | - | skip（表结构与系分核对见 Step2） |

---

## Step 2 — Functionality (Artifact B)

| REQ | Scenario | Spec Evidence (original text/section) | Associated File | Status | Code Evidence (file/test/interface) |
|-----|----------|----------------------|----------|------|----------------------------|
| REQ-F01 | Given 合法 name/description/tenantId，When POST /api/todo，Then 持久化并返回 SUCCESS+TodoItemDTO（R04） | design §5.1.2 W01、§5.1.3 R04 | `TodoController.java` / `TodoServiceImpl.java` | ✅ | `TodoController.java:49-58`; `TodoServiceImpl.java:41-59,85-97`; `TodoServiceImplTest.java:70-99` |
| REQ-F01 | R01：name 为空或超长 → TODO_001（HTTP 200） | design §5.1.2 错误码表、R01 | `CreateTodoRequest.java` / `GlobalExceptionHandler.java` | ✅ | `CreateTodoRequest.java:27-28`; `GlobalExceptionHandler.java:100-104` |
| REQ-F01 | R02：description 超长 → TODO_002（HTTP 200） | design §5.1.2 错误码表、R02 | `CreateTodoRequest.java` / `GlobalExceptionHandler.java` | ✅ | `CreateTodoRequest.java:32`; `GlobalExceptionHandler.java:100-104` |
| REQ-F01 | R03：X-Tenant-Id 缺失/空白 → TODO_003（HTTP 200） | design §5.1.2 请求头表、R03 | `TodoController.java` / `TodoServiceImpl.java` | ✅ | `TodoController.java:50-51`; `TodoServiceImpl.java:43-45`; `TodoServiceImplTest.java:127-139` |
| REQ-F01 | R04：插入受影响行数 != 1 → TODO_500（HTTP 500） | design §5.1.3 R04、异常场景表 | `TodoServiceImpl.java` / `GlobalExceptionHandler.java` | ✅ | `TodoServiceImpl.java:49-53`; `GlobalExceptionHandler.java:38-42`; `TodoServiceImplTest.java:144-154` |
| REQ-F01 | 接口路径 POST /api/todo，出参 {code,msg,data}，gmtCreate 格式 yyyy-MM-dd HH:mm:ss | design §4.1 W01、§5.1.2 出参表 | `TodoController.java` / `TodoServiceImpl.java` | ✅ | `TodoController.java:22-23,49`; `TodoServiceImpl.java:29,94-95` |
| REQ-F01 | 表结构 6 字段 + 索引与系分一致 | design §5.1.1.1 | `TodoItemDO.java` / `src/test/resources/schema.sql` | ✅ | `TodoItemDO.java:13-29`; `schema.sql:4-16`（生产 DDL 见 `docs/ARCHITECTURE.md:42-55`） |

---

## Step 3 — Readability Check (Artifact C)

| ID | Check Item | Status | Notes (write `path:line` for hits) |
|----|--------|------|----------------------------|
| A1 | Source file format | ✅ | UTF-8，无 Tab，文件名与类名一致（13 个文件） |
| A2 | Source file structure/import order | ✅ | package→import（static/非 static 分组、ASCII 升序）→类，无通配符 import |
| A3 | Code style | ✅ | K&R 大括号、4 空格缩进、行宽 ≤120、空行分隔成员 |
| A4 | Naming conventions | ✅ | UpperCamelCase/lowerCamelCase/UPPER_SNAKE_CASE；`buildTodoItemDO`/`convertToDTO` 为 DO/DTO 约定缩写（P2 备注，不单独计问题） |
| A5 | Coding practices | ⚠️ | P2：`CreateTodoRequest.java:18` 常量 `FIELD_DESCRIPTION` 已定义但全仓库未引用（死代码） |
| A6 | Specific element styles | ✅ | 修饰符顺序、注解排列、`L` 后缀均合规 |
| A7 | Javadoc conventions | ✅ | public 类/方法均有 Javadoc，@param/@return 顺序正确 |

---

## Step 4 — Reliability Check (Artifact D)

**script 预扫（`scan-all-rules.sh src/main/java src/test/java`，52/222 规则）**：

```
=== Step 4 Rule Scan (B/M/I + A/S/G) ===
Targets: src/main/java src/test/java
Engine:  ripgrep

[P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69

=== Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned ===
```

### 4.1 Bug Patterns (`bug-pattern-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| B001 | ✅ | 无 `LocalDateTime.parse`/`UUID.fromString` 字面量解析 |
| B002 | N/A | 无数组比较 |
| B003 | N/A | 无 `Arrays.fill` |
| B004 | N/A | 无数组 `toString` |
| B005 | N/A | 无 `Arrays.asList` 基本类型数组 |
| B006 | N/A | 使用 AssertJ，无 `assertEquals` 参数顺序问题 |
| B007 | N/A | 无捕获 Throwable/Error |
| B008 | N/A | 无线程池创建 |
| B009 | N/A | 无移位运算 |
| B010 | N/A | 无 BigDecimal |
| B011 | ✅ | `AFFECTED_ROWS_SUCCESS != affectedRows` 为 int 比较，无包装类 `==` |
| B012 | N/A | 无 Calendar |
| B013 | N/A | 无 Calendar |
| B014 | N/A | 无集合按不兼容类型查询 |
| B015 | N/A | 无 Collection.toArray |
| B016 | N/A | 无 Comparable 实现 |
| B017 | N/A | 无 `this == null` |
| B018 | N/A | 无三元数值提升 |
| B019 | N/A | 无 Money 类 |
| B020 | N/A | 无常量乘法溢出 |
| B021 | N/A | 无 Jedis |
| B022 | ✅ | 使用 `DateTimeFormatter`，未使用 `SimpleDateFormat` |
| B023 | ✅ | 无未抛出的异常实例 |
| B024 | N/A | 无 Thread |
| B025 | N/A | 无双括号初始化 |
| B026 | N/A | 无 `x.equals(null)` |
| B027 | N/A | 无 equals 重写 |
| B028 | N/A | 无 commons DateUtil |
| B029 | ✅ | setter 赋值字段正确（`TodoItemDO`、`TodoItemDTO`） |
| B030 | N/A | 无浮点比较 |
| B031 | N/A | 无 `String.format` |
| B032 | N/A | 无注解反射 |
| B033 | N/A | 无 Unsafe |
| B034 | N/A | 无 Hashtable |
| B035 | N/A | 无恒等二元表达式 |
| B036 | N/A | 无 IdentityHashMap |
| B037 | N/A | 无可变参数条件表达式 |
| B038 | ✅ | 无递归 |
| B039 | N/A | 无 indexOf |
| B040 | N/A | 无 Class.isInstance |
| B041 | N/A | 无 JDBC 手工连接 |
| B042 | N/A | JUnit 5，无 JUnit3 测试 |
| B043 | N/A | 无内部类测试 |
| B044 | N/A | 无 JUnit3/JUnit4 混用 |
| B045 | N/A | 无锁 |
| B046 | N/A | 无循环条件问题 |
| B047 | N/A | 无数值比较转换 |
| B048 | N/A | 无 Math.round |
| B049 | ✅ | 日期格式 `yyyy-MM-dd HH:mm:ss` 使用 `dd`/`yyyy` |
| B050 | ✅ | 24 小时制 `HH` 未搭配 `a` |
| B051 | N/A | 无 `Boolean.getBoolean` |
| B052 | ✅ | 未使用 `YYYY` 周历年 |
| B053 | ✅ | `assertThatThrownBy` 断言异常，无 try-catch 吞断言 |
| B054 | N/A | 无 EqualsTester |
| B055 | ✅ | Mockito `when(...).thenReturn/thenAnswer(...)`、`verify(mock, times(1))` 用法正确 |
| B056 | N/A | 无 `Arrays.asList` |
| B057 | N/A | 无集合增强 for 修改 |
| B058 | N/A | 无集合自传参 |
| B059 | N/A | 无 `Collections.nCopies` |
| B060 | N/A | 无三元 null 拆箱 |
| B061 | N/A | 无 sun.misc Base64 |
| B062 | N/A | 无 ClassLoader 强转 |
| B063 | N/A | 无 javax.xml.bind |
| B064 | N/A | 无 Optional |
| B065 | ✅ | 无 POJO 自赋值 |
| B066 | N/A | 无 Math.random |
| B067 | N/A | 无 Random 取模 |
| B068 | ✅ | 无变量自赋值（`this.todoItemMapper = todoItemMapper` 正确） |
| B069 | N/A | 无 compareTo |
| B070 | N/A | 无 equals 自比较 |
| B071 | N/A | 无 size()>=0 |
| B072 | N/A | 无 Stream.toString |
| B073 | N/A | 无 StringBuilder |
| B074 | N/A | 无 substring(0) |
| B075 | N/A | 无 for 循环 |
| B076 | N/A | 无 `@Transactional` |
| B077 | N/A | 无 catch Throwable |
| B078 | ✅ | AssertJ 断言两侧对象不同（captor 值 vs 常量） |
| B079 | ✅ | `@Mock`/`@InjectMocks` 未显式赋值 |
| B080 | ✅ | 5 个测试方法均含 assertThat/assertThatThrownBy/verify |
| B081 | N/A | 无集合排序 |
| M001 | N/A | 无连续相同条件判断 |
| M002 | N/A | 无 instanceof |
| M003 | N/A | 无包装类构造器 |
| M004 | ✅ | 无 printStackTrace，异常均经日志记录 |
| M005 | N/A | 无内部类 |
| M006 | N/A | 无复杂布尔常量表达式 |
| M007 | ✅ | 无空 catch |
| M008 | N/A | 无 equals/hashCode 重写 |
| M009 | N/A | 无跨类型 equals |
| M010 | N/A | 无位运算 |
| M011 | N/A | 无 switch |
| M012 | N/A | 无 finally |
| M013 | N/A | 无浮点强转 |
| M014 | N/A | 无枚举 getClass |
| M015 | N/A | 无继承字段隐藏 |
| M016 | ⚠️ | **命中（预扫）P1**：`TodoServiceImpl.java:69` 使用 `LocalDateTime.now()` 依赖 JVM 默认时区，未显式指定 ZoneId（同时对应 G14.3） |
| M017 | N/A | 无缺 `@Test` 的测试方法 |
| M018 | N/A | 无 Lock |
| M019 | N/A | 无枚举 switch |
| M020 | ✅ | 重写方法（`toString`/`createTodo`）均带 `@Override` |
| M021 | N/A | 无 equals |
| M022 | N/A | 无 Optional |
| M023 | N/A | 无打印未重写 toString 的对象 |
| M024 | N/A | 无 Optional |
| M025 | N/A | 无内部类 |
| M026 | ✅ | 测试 `@Mock` 非 static |
| M027 | N/A | 无 ThreadLocal |
| I001 | ✅ | 异常断言使用 AssertJ `isInstanceOf` + `hasFieldOrPropertyWithValue("errorCode", ...)`，校验错误码细节 |
| I002 | N/A | 无 @DoNotMock |
| I003 | N/A | 无 @AutoValue |
| I004 | ✅ | 未使用 `java.util.Date`，使用 `LocalDateTime` |
| I005 | N/A | 无 JUnit3 |
| I006 | N/A | 无按命名约定 setUp |
| I007 | N/A | 无按命名约定 tearDown |
| I008 | N/A | 无 dataProvider |
| I009 | N/A | 统计类规则不启用 |
| I010 | N/A | 无容器启动测试 |

### 4.2 Reliability (`reliability-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| G1.1 | N/A | 无读后写事务/锁场景（纯 INSERT） |
| G1.2 | N/A | 无加锁更新 |
| G1.3 | N/A | 无乐观锁 |
| G1.4 | N/A | 无多资源锁 |
| G2.1 | N/A | `TodoServiceImpl.java:49` 无幂等键；系分 §5.1.3 并发控制已明确「无需幂等键，重复提交产生多条记录符合语义」 |
| G2.2 | N/A | 无重试/定时任务/MQ |
| G2.3 | N/A | 无幂等键约定 |
| G3.1 | N/A | 单库单表单条 INSERT，无分布式事务 |
| G3.2 | N/A | 无 `@Transactional`，无外部 I/O |
| G4.1 | ✅ | SQL 仅单条 INSERT（`TodoItemMapper.xml:8-9`），无复杂分支 |
| G4.2 | N/A | 无 WHERE 条件 |
| G4.3 | N/A | 无列表查询 |
| G5.1 | N/A | 无 MQ |
| G6.1 | N/A | 无缓存 |
| G6.2 | N/A | 无缓存双写 |
| G7.1 | N/A | 无调度任务 |
| G7.2 | N/A | 无调度任务 |
| G8.1 | ✅ | 异常路径均有日志/向上抛出，无吞异常（`GlobalExceptionHandler.java:36-89`） |
| G8.2 | N/A | 仅依赖 MySQL，无外部非线性依赖 |
| G8.3 | N/A | 无手工 I/O/连接/锁资源 |
| G8.4 | N/A | 无线程池 |
| G8.5 | N/A | 无 ThreadLocal |
| G8.6 | N/A | 无线程池 |
| G9.1 | ✅ | DB 异常由 `DataAccessException`（`GlobalExceptionHandler.java:71-76`）与兜底异常处理 |
| G9.2 | ✅ | HikariCP `connection-timeout: 3000`（`application.yml:16`），最大 10 连接，内部低并发场景足够 |
| G9.3 | N/A | 无重试逻辑 |
| G10.1 | ✅ | `ApiResponse.data` 错误时为 null，语义清晰 |
| G10.2 | N/A | 首版接口，无兼容升级 |
| G11.1 | ✅ | 5 个测试方法（7 执行用例），均有断言（`TodoServiceImplTest.java:70-169`） |
| G11.2 | ⚠️ | **P2**：缺少 Controller `@WebMvcTest` 切片测试与 DAO H2 集成测试；`src/test/resources/application-test.yml`、`schema.sql` 已配置但无测试引用（`docs/ARCHITECTURE.md:67-72` 测试策略要求） |
| G11.3 | ✅ | tenantId 空值防御校验（`TodoServiceImpl.java:43`） |
| G11.4 | N/A | 无数值运算 |
| G12.1 | N/A | 非资金场景 |
| G12.2 | N/A | 非资金场景 |
| G13.1 | ✅ | 业务异常 WARN、系统异常 ERROR、正常 INFO（`GlobalExceptionHandler.java:39,44,61,73,86`；`TodoServiceImpl.java:51,56`） |
| G14.1 | N/A | 无金额 |
| G14.2 | ⚠️ | **P1**：租户 ID 取自用户可控请求头 `X-Tenant-Id`（`TodoController.java:51`），系分 §6.4.2.1 要求来自登录上下文（假设 A01 本期无认证） |
| G14.3 | ⚠️ | **P1**：`LocalDateTime.now()` 未显式指定时区（`TodoServiceImpl.java:69`），与 `application.yml` `serverTimezone=Asia/Shanghai` 存在跨环境不一致风险（同 M016） |
| G14.4 | ✅ | `DateTimeFormatter` 仅格式化无时区的 `LocalDateTime`，无跨区解析场景 |
| G15.1 | N/A | 新增表，无存量结构变更 |
| G15.2 | N/A | 无新旧接口共存 |
| G15.3 | N/A | 无灰度切换需求 |
| G16.1 | ⚠️ | **P2**：无调用量/成功率/耗时指标埋点（系分 §7.1 已规划，本期未实现） |
| G16.2 | ⚠️ | **P2**：`GlobalExceptionHandler.java:61` 参数校验失败日志仅含 field/message，缺少 tenantId 等上下文，排障困难 |
| G16.3 | ✅ | 日志级别正确 |
| G16.4 | ✅ | 无空 catch / printStackTrace |
| G17.1 | ⚠️ | **P2**：无配置开关支持紧急关闭（系分 §7.3 已规划，本期未实现） |
| G17.2 | N/A | 无降级通道场景（仅 DB 写入） |
| G17.3 | N/A | 无数据变更脚本 |
| G18.1 | ✅ | 参数校验（`@Valid` + JSR-303）在接入层拦截 |
| G18.2 | ✅ | MyBatis `#{}` 预编译，无 `${}` |
| G18.3 | ✅ | 无凭证硬编码，日志无敏感信息 |

### 4.3 Security (`security-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| S1.1 | ✅ | `TodoItemMapper.xml:8-9` 全部 `#{}` 参数绑定，无 `${}` |
| S1.2 | N/A | 无动态排序/表名字段名 |
| S1.3 | N/A | 无 LIKE/IN 查询 |
| S2.1 | N/A | 纯 JSON 接口，无 HTML/JS 输出 |
| S2.2 | N/A | 无富文本 |
| S2.3 | N/A | 无模板引擎 |
| S3.1 | N/A | 无外部 URL 请求 |
| S3.2 | N/A | 无 302 跳转 |
| S3.3 | N/A | 无外部调用 |
| S4.1 | N/A | 无命令执行 |
| S4.2 | N/A | 无文件/镜像操作 |
| S5.1 | N/A | 无 XML 解析（MyBatis XML 为本地 DTD，非用户输入） |
| S5.2 | N/A | 无 XPath |
| S6.1 | N/A | 无自定义反序列化 |
| S6.2 | N/A | 无 `@JsonTypeInfo` 多态反序列化 |
| S6.3 | N/A | 无敏感字段 |
| S7.1 | N/A | 无文件上传 |
| S7.2 | N/A | 无文件路径操作 |
| S7.3 | N/A | 无文件上传 |
| S8.1 | ⚠️ | **P2**：接口本身无登录态校验，依赖系分假设 A01 的外部统一认证拦截器（本期未实现）；租户由请求头透传，接入认证后需改为上下文取值 |
| S8.2 | ✅ | 创建使用 POST（`TodoController.java:49`） |
| S8.3 | ⚠️ | **P2**：返回自增 ID 可预测；内部工具低敏感场景 |
| S8.4 | N/A | 无 Cookie |
| S9.1 | ✅ | DB 凭证经环境变量注入（`application.yml:11-12`），无硬编码 |
| S9.2 | ✅ | 日志仅输出 name/tenantId（设计确认非敏感），无密码/token |
| S9.3 | N/A | 内部服务，传输加密由接入层承载 |
| S9.4 | N/A | 无随机数 |
| S10.1 | N/A | 纯后端 API，无浏览器会话 CSRF 场景 |
| S10.2 | N/A | 未配置 CORS |
| S10.3 | N/A | 无重定向 |

---

## Step 5 — Custom Extension Check (Artifact E)

### 5.1 Custom Extension (`customized-checklist.md`)

| ID | Status | Notes |
|----|------|------|
| U1.1 | N/A | `customized-checklist.md` 仅含示例项，项目级自定义规则未启用 |
| U1.2 | N/A | 同上 |
| U1.3 | N/A | 同上 |
| U2.1 | N/A | 同上 |
| U2.2 | N/A | 同上 |
| U2.3 | N/A | 同上 |

---

## Final Check (Anti-Omission)

- [x] Each file in the execution queue has `Step2`, `Step3`, **S1-S10 / G1-G17** columns all non-`⬜` (except skipped files);
- [x] Every REQ/Scenario in Step 2 is non-`⬜`
- [x] A1-A7 in Step 3 are all non-`⬜`
- [x] All **G/S** and **B001-B081 / M001-M027 / I001-I010** IDs in Step 4 are non-`⬜` (`N/A` allowed, with reason)
- [x] All U* IDs in Step 5 are non-`⬜` (`N/A (custom rules not enabled)` allowed)
- [x] All `❌/⚠️` are written into report, including `ID + path:line`
- [x] Dynamic verification note: 环境无 `mvn`/`gradle`（`command -v` 无结果），编译与单测未能执行，本次为静态评审
