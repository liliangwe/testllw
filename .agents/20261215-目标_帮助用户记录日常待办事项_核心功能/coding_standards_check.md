# 编码规范检查报告（Issue Fix）

> **模块**: todo · **日期**: 2026-12-15 · **审查者**: AI (dtazziboot-java-coding-standards v1.1.0)
> **交叉引用**: [cr_report.md](./cr_report.md) · [design.md](./design.md) · [impl.md](./impl.md)

---

## 模块进度追踪

| 序号 | 模块 | READ | TEST | IMPL | CHECK | DOCS | 状态 |
|:----:|------|:----:|:----:|:----:|:-----:|:----:|------|
| 1 | todo | ✅ | ✅ | ✅ | ✅ | ✅ | 已完成 |

---

## 📖 READ: todo

**模块职责**：内部用户待办事项创建（F01 新增待办事项，最小闭环仅创建）。

**本次修复范围（来源于 `cr_report.md` Fix Task List）**：
- P1 `M016` / `G14.3`：`TodoServiceImpl` 创建时间显式指定业务时区
- P2 `G11.1`：补充 `HttpMessageNotReadableException` 处理分支测试
- P2 `G16.2`：请求体解析失败日志补充请求上下文
- P2：修正注释/文档中沿用旧系分的规则编号

**已加载规范**：
- [x] datetime.md — 日期时间（显式时区、`LocalDateTime` / `DateTimeFormatter`）
- [x] exception-logging.md — 异常日志（SLF4J 占位符、场景上下文）
- [x] unit-testing.md — 单元测试（AAA、命名、断言、Mock 原则）
- [x] comments.md — 注释（规则编号一致性）

---

## 🧪 TEST: todo

**新增测试文件**：`src/test/java/com/example/todo/common/exception/GlobalExceptionHandlerTest.java`

| Method | Test scenario | Status |
|--------|---------------|:----:|
| `should_returnParamInvalid_when_requestBodyIsInvalidJson` | 非法 JSON 请求体 → `TODO_001` + HTTP 200 | ✅ |
| `should_returnParamInvalid_when_requestBodyIsMissing` | 请求体缺失 → `TODO_001` + HTTP 200 | ✅ |

**既有测试**：`TodoServiceImplTest`（6 个测试方法，含 1 个参数化用例，覆盖正常创建、描述为空、trim/空白描述、租户缺失、影响行数异常、数据库异常），本次仅同步修正注释中的规则编号。

**Test coverage summary**：
- SUT: `GlobalExceptionHandler#handleHttpMessageNotReadableException`
- Number of test methods: 2（新增）
- Covered scenarios: 异常路径 ✓（非法 JSON、请求体缺失）

---

## 💻 IMPL: todo

**变更文件**：
- `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` — 新增 `BUSINESS_ZONE_ID = ZoneId.of("Asia/Shanghai")`，`LocalDateTime.now(BUSINESS_ZONE_ID)`；租户校验注释 R04 → R05
- `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` — `handleHttpMessageNotReadableException` 注入 `HttpServletRequest`，日志补充 `method` / `uri` / `tenantId` 上下文
- `src/test/java/com/example/todo/common/exception/GlobalExceptionHandlerTest.java` — 新增请求体解析异常切片测试（MockMvc standalone）
- `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` — 注释规则编号 R03 → R04、R04 → R05
- `docs/modules/todo/README.md` — 关键类职责中的规则编号 R04/R03 → R05/R04

**编译验证**：⚠️ 环境受限 — 当前环境无 `mvn`（`command -v mvn` 无输出）且无本地 Maven 仓库，无法解析 Spring Boot / MyBatis 依赖执行编译与测试。

---

## ✅ CHECK: todo

#### L1 静态检查

| # | 检查域 | 检查项 | 规范来源 | 符合情况 | 证据/说明 |
|:--:|--------|--------|----------|:--------:|-----------|
| 1 | 命名规范 | 类名大驼峰、方法小驼峰、常量全大写 | naming.md | ✅ | `BUSINESS_ZONE_ID` / `TENANT_ID_HEADER` 均为 UPPER_SNAKE_CASE；测试类 `GlobalExceptionHandlerTest` |
| 2 | 时区处理 | 时间获取显式指定时区，避免依赖 JVM 默认时区 | datetime.md | ✅ | `TodoServiceImpl.java`：`LocalDateTime.now(BUSINESS_ZONE_ID)`，与 `application.yml` 的 `serverTimezone=Asia/Shanghai`、`time-zone: GMT+8` 一致 |
| 3 | 日期格式 | 使用 `yyyy-MM-dd HH:mm:ss`、`DateTimeFormatter` | datetime.md | ✅ | 既有 `DATE_TIME_FORMATTER` 未变更 |
| 4 | 异常日志 | SLF4J 占位符、包含场景上下文，无字符串拼接/`printStackTrace` | exception-logging.md | ✅ | `GlobalExceptionHandler.java` 解析失败日志包含 `method`/`uri`/`tenantId`/`errorMessage`，使用 WARN 级别 |
| 5 | 安全规范 | 日志不输出敏感凭证；输入校验 `@Valid`；SQL `#{}` 参数化 | security.md | ✅ | 新增日志仅含请求方法与路径、租户 ID，无敏感数据；本次未改 SQL |
| 6 | 注释规范 | 注释中的业务规则编号与系分 R01–R07 一致 | comments.md | ✅ | 已统一 `TodoServiceImpl`、`TodoServiceImplTest`、`docs/modules/todo/README.md` |
| 7 | 单元测试 | 测试类与 SUT 同包、`*Test` 命名、AAA 结构、断言具体值 | unit-testing.md | ✅ | `GlobalExceptionHandlerTest` 包路径 `com.example.todo.common.exception` 与 SUT 一致；断言 HTTP 200 与 `code`/`msg` 具体值；仅 Mock 依赖 `TodoService` |
| 8 | 格式规范 | 4 空格缩进、无 Tab、行宽 ≤120、import 分组有序 | formatting.md | ✅ | 新增/修改文件人工核对通过 |
| 9 | 事务规范 | 单表写入使用本地事务 | design.md §5.1.3.1 | ✅ | `@Transactional(rollbackFor = Exception.class)` 保持不变 |

#### L2 动态验证

| Verification item | Status | Description |
|--------|:----:|------|
| Compilation verification | ⚠️ | 跳过：当前环境无 `mvn`（`command -v mvn` 无输出），无本地 Maven 仓库 |
| Unit test verification | ⚠️ | 跳过：同上，无法解析 Spring Boot / MockMvc / JUnit 依赖 |

#### Pending Manual Verification

请在具备 Maven 环境的机器执行：

```bash
mvn compile -DskipTests
mvn test -Dtest=TodoServiceImplTest,GlobalExceptionHandlerTest
```

**Issues found**：无遗留问题；CR 报告 Fix Task List 中 P1 1 项、P2 3 项已全部修复。

---

## 📝 DOCS: todo

**Document operations**：
- 架构文档：无需变更（未新增模块）
- 模块文档：更新 `docs/modules/todo/README.md` 规则编号
- 编码报告：写入 `.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/coding_standards_check.md`
