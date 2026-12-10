# Code Review Report

> **Change** 待办事项核心功能-新增待办事项 · **分支** `task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-ba340a15-bbfa-45c2-bcfa-319a23c11dd5` · **HEAD** `5c94ccd` · **日期** 2026-12-10 · **审查者** AI
>
> 等级：P0 = 阻塞合并；P1 = 合并前应修复/需明确接受；P2 = 可选改进。

---

## 1. 审查范围

| 项 | 值 |
|----|-----|
| 审查基线 | `45d7ce0`（上一轮问题修复提交）→ `5c94ccd`（本轮编码提交） |
| 本轮变更 | 4 个文件，`+402 / -1` |
| 关联实现 | 新增待办事项全链路（Controller → Service → Mapper XML → H2 测试库） |

| 文件 | 变更类型 | 角色 |
|------|----------|------|
| `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | 修改 | 业务服务：显式业务时区生成 `gmt_create/gmt_modified` |
| `src/test/java/com/example/todo/controller/TodoControllerTest.java` | 新增 | Web 层切片测试（校验、租户透传、错误码映射） |
| `src/test/java/com/example/todo/dao/mapper/TodoItemMapperTest.java` | 新增 | DAO 层 H2 集成测试（INSERT 列、自增主键回填） |
| `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | 修改 | Service 单测新增时区回归用例 |

### 验证方式与限制

- **已执行**：`git status/log/show/diff` 静态核对；逐文件通读实现、测试、`pom.xml`、`application.yml`、`application-test.yml`、`schema.sql`；对照 `design.md` 业务规则 R01–R04 与错误码契约。
- **未执行**：`mvn test`。当前运行环境无 JDK 与 Maven（`java`、`mvn`、`javac` 均不存在，`/usr/lib/jvm` 为空），且 `impl.md` 已记录同一环境缺口。
- **结论边界**：测试逻辑经静态审查与编译语义核对，但**未经真实执行**；不排除运行期依赖/上下文装配问题。本报告不将“测试通过”作为结论依据。

---

## 2. 功能契约核对（对照 design.md）

### REQ-F01：新增待办事项（W01 / POST /api/todo）

| 契约点 | 结果 | 代码证据 | 说明 |
|--------|------|----------|------|
| R01 事项名称不能为空 → TODO_001 | ✅ | `CreateTodoRequest.java:27`；`GlobalExceptionHandler.java:100-103` | `@NotBlank`，空白串亦被拦截 |
| R02 名称 ≤200 → TODO_001 | ✅ | `CreateTodoRequest.java:28`；`TodoControllerTest.java:149-163` | 边界值 201 字符用例已覆盖 |
| R03 描述 ≤2000 → TODO_002 | ✅ | `CreateTodoRequest.java:32`；`TodoControllerTest.java:171-185` | 边界值 2001 字符用例已覆盖 |
| R04 租户缺失 → TODO_003 | ⚠️ | `TodoServiceImpl.java:53-55`；`TodoController.java:50-51` | 缺失判定正确；但租户来源为客户端可伪造的请求头（见 P1-2，系分假设 A01 已登记） |
| 成功返回 id/name/description/gmtCreate | ✅ | `TodoServiceImpl.java:96-108`；`TodoItemMapper.xml:6-10` | 自增主键 `useGeneratedKeys` 回填，DTO 字段与系分响应示例一致 |
| 统一出参 `{code,msg,data}` | ✅ | `ApiResponse.java:36-50` | 成功 `SUCCESS`，失败 `data=null` |
| 业务失败 HTTP 200 / 系统失败 HTTP 500 | ✅ | `GlobalExceptionHandler.java:36-46,71-76` | 与 `docs/ARCHITECTURE.md:37` 约定一致 |
| SQL 参数化、无拼接 | ✅ | `TodoItemMapper.xml:8-9` | 全部 `#{}`，无 `${}` |
| 租户隔离字段写入 | ✅ | `TodoItemMapper.xml:8`；`TodoServiceImpl.java:82` | `tenant_id` 随请求写入 |

功能主链路与最小闭环（仅创建）完整，无越界实现（未新增查询/更新/删除）。

---

## 3. 问题清单

### P0（阻塞）

- 无。

### P1（合并前应修复或明确接受）

**P1-1 请求体格式错误被兜底处理为 HTTP 500 / TODO_500**

- 位置：`src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java:84-89`
- 现象：`@RestControllerAdvice` 仅显式处理 `BusinessException`、`MethodArgumentNotValidException`、`DataAccessException`，其余异常统一落入 `@ExceptionHandler(Exception.class)` 并返回 `500 + TODO_500`。Spring MVC 在参数解析阶段抛出的 `HttpMessageNotReadableException`（空 body、非法 JSON）、`HttpMediaTypeNotSupportedException`（错误 Content-Type）也会被该兜底分支捕获。
- 影响：客户端错误被上报为服务端故障，污染错误率与告警；调用方拿到“系统异常，请稍后重试”，无法定位请求问题。与系分“参数校验失败返回业务错误码”的语义不符。
- 建议：新增显式处理器，将可读性/媒体类型/方法不支持类异常映射为参数校验错误（如 `TODO_001`，HTTP 200；或明确约定 400 + 专用错误码），保留 `Exception` 兜底仅承接真正的未知异常；同时补充对应 `@WebMvcTest` 用例（非法 JSON、空 body、`text/plain`）。
- 判定：非核心创建路径阻塞，但属于契约与可观测性缺陷，投产前应修复。

**P1-2 租户 ID 取自客户端可控请求头（残余安全风险）**

- 位置：`src/main/java/com/example/todo/controller/TodoController.java:49-51`
- 现象：`X-Tenant-Id` 由调用方任意填写，服务端未做来源校验。`docs/modules/todo/README.md:28,108` 与 `impl.md` D01/D02 已将其登记为系分假设 A01 的临时占位方案，Service 侧契约保持可替换。
- 影响：接入认证前，任何能访问该接口的调用方都可伪造租户，写入/污染其他租户数据；多租户隔离仅具形式意义。内部网络 + 低并发场景下风险可控，但一旦端口暴露或网关未做身份校验即成为越权写入。
- 建议：将该偏差保持为“仅限内网/未认证期”的显式约束，在配置或网关层拒绝外部直达；接入统一认证拦截器后改为从登录上下文取租户，并补一条“请求头被伪造时不生效”的集成测试。若本迭代无法接入认证，至少加启动期显式开关（如 `todo.tenant.header-trusted=true`）并在生产配置中关闭。
- 判定：设计已披露并接受，不作为本轮代码阻塞项；作为投产前必须关闭的遗留项跟踪。

### P2（可选改进）

**P2-1 多字段同时校验失败时错误码不确定，未知字段默认映射为 TODO_002**

- 位置：`GlobalExceptionHandler.java:57-63,100-104`
- 说明：仅取 `getFieldError()` 第一个错误，而 Hibernate Validator 的字段错误顺序不保证稳定；`resolveValidationErrorCode` 对非 `name` 字段一律返回 `TODO_002`。若后续新增字段，会被错误标注为“描述超长”。
- 建议：按“name 优先、其余字段显式映射、未知字段返回通用参数错误码”的确定性策略实现；避免用 `else` 兜底业务错误码。

**P2-2 校验提示文案与系分规则表不一致**

- 位置：`CreateTodoRequest.java:28,32`；`TodoControllerTest.java:161,183`
- 说明：系分 R02/R03 约定提示“事项名称过长”“事项描述过长”，实现为“事项名称长度不能超过200字符”“事项描述长度不能超过2000字符”。语义等价但契约文本不一致，且测试直接断言实现文案，固化了偏差。
- 建议：二选一对齐——修改注解文案贴合系分，或更新 `design.md`/模块文档登记文案偏差，避免后续联调按文档断言失败。

**P2-3 租户 ID 未做长度/格式校验，超长值会退化为 TODO_500**

- 位置：`TodoController.java:51`；`TodoItemMapper.xml:8`；表字段 `tenant_id VARCHAR(32)`
- 说明：请求头无长度约束，超过 32 字符时由数据库抛 `DataAccessException`，最终返回“系统异常”，而实际是参数问题。
- 建议：在 Controller/Service 入口校验 `tenantId` 长度（≤32）与字符集，或对超长值返回 `TODO_003`。

**P2-4 业务时区硬编码，与 YAML 配置存在双份事实来源**

- 位置：`TodoServiceImpl.java:32-39`；`application.yml:10,20`
- 说明：`Asia/Shanghai` 同时出现在 JDBC `serverTimezone`、Jackson `time-zone` 与 Java 常量中，任一配置调整都可能漂移；常量 `BUSINESS_TIME_ZONE_NAME` 仅用于构造 `ZoneId`，层级略冗余。
- 建议：抽取为配置项（如 `todo.business-time-zone`）或注入 `Clock`，测试可直接替换 `Clock`，比修改 JVM 默认时区更稳定。

**P2-5 测试全局修改 JVM 默认时区，存在并发泄漏风险**

- 位置：`TodoServiceImplTest.java:120-146`
- 说明：`TimeZone.setDefault` 是进程级状态，`finally` 恢复只能覆盖正常/异常路径；若未来开启 JUnit 并行执行，可能干扰同时运行的其他用例。
- 建议：使用 JUnit `@ResourceLock(Resources.TIME_ZONE)`，或在引入 `Clock` 后移除全局时区操作。当前无并行配置，不阻塞。

**P2-6 生产 DDL 无迁移脚本，部署依赖手工执行**

- 位置：`docs/ARCHITECTURE.md:42-55`；`src/test/resources/schema.sql:1-16`
- 说明：仓库仅提供文档中的建表 SQL 与测试用 H2 脚本，缺少可纳入发布流程的 MySQL 迁移文件；环境初始化遗漏会导致首次写入直接 TODO_500。
- 建议：补充 `db/migration` 或运维发布脚本，并在部署清单中登记表结构前置条件。

### Nits / 建议

- 🟢 `name` 仅做 `@NotBlank`，未去除首尾空白：`" 名称 "` 会原样入库，建议入口 trim 后判空，减少重复/脏数据。
- 🟢 `TodoControllerTest` 中 `@MockBean` 在 Spring Boot 3.4 起已废弃；当前 3.2.5 无影响，升级时改用 `@MockitoBean`。
- 💡 失败响应 `msg` 直接透出校验注解文案，后续如需国际化可改为错误码到文案的集中映射。
- 💡 单条 INSERT 无 `@Transactional` 是合理的；若后续创建后追加通知/关联写入，应在 Service 公共方法上补事务边界。

---

## 4. 值得肯定

- 🎉 本轮将上一轮 P1（`LocalDateTime.now()` 依赖 JVM 默认时区）修复为显式业务时区，并新增**能真正捕获回归**的用例（把 JVM 默认时区强制为 UTC 后断言仍落在 Asia/Shanghai 区间），修复与测试闭环。
- 🎉 补齐 Web 切片测试与 H2 DAO 集成测试，覆盖正常路径、R01–R03 边界、租户缺失、写入 0 行、数据库不可用；测试分层与 `docs/ARCHITECTURE.md:67-72` 策略一致。
- 🎉 构造器注入、常量集中、日志带 `isInfoEnabled` 判断、SQL 全参数化、错误码集中定义，整体符合项目现有架构惯例。
- 🎉 严格保持最小闭环，未引入查询/更新/删除及状态、标签等系分排除项。

---

## 5. 结论

- **合并建议**：✅ 通过（可合并），附 2 项 P1 重要建议与 6 项 P2。
- **阻塞项**：无。
- **必须跟踪**：P1-1（非法请求被映射为 500）建议本轮或紧邻迭代修复；P1-2（租户请求头可伪造）为已披露的设计假设，投产前必须由认证上下文替换或加可信来源约束。
- **验证声明**：本轮未执行 `mvn test`（环境无 JDK/Maven），测试结论来自静态审查，非运行结果；部署前需在具备 JDK 17 + Maven 的环境执行 `mvn test` 并做一次接口冒烟。
- **一句话**：创建主链路、错误码与最小闭环实现完整，时区修复及测试补强质量良好；剩余风险集中在异常映射边界与未接入认证前的租户信任边界。
