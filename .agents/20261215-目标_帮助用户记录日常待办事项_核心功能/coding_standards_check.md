# 编码规范检查报告

> **模块**: todo · **日期**: 2026-12-15 · **审查者**: AI（指定技能 `dtazziboot-java-coding-standards` 未在当前技能注册表中提供，参照仓库既有 `coding_standards_check.md` 与本轮 `design.md` v1.1 执行静态检查）

---

## 📖 READ: todo

**模块职责**：待办事项创建（最小闭环，仅新增）。

**关键类**：
- `TodoController` — `POST /api/todo` 接入层，透传 `X-Tenant-Id`
- `TodoService` / `TodoServiceImpl` — 租户校验、实体组装、持久化、DTO 转换
- `TodoItemMapper` / `TodoItemMapper.xml` — MyBatis 新增与主键回填
- `TodoItemDO` / `TodoItemDTO` / `CreateTodoRequest` — 数据与传输对象
- `ApiResponse` / `TodoErrorCode` / `BusinessException` / `GlobalExceptionHandler` — 公共层

---

## ✅ CHECK: todo

### L1 静态检查（本轮增量）

| # | 检查项 | 规范/设计依据 | 结论 | 说明 |
|---|--------|---------------|:----:|------|
| 1 | 新增待办事项接口与出参 | design v1.1 4.1 / 5.1.2 | ✅ | `POST /api/todo`，`{code,msg,data}`，仅返回 `id/name/description/gmtCreate` |
| 2 | 参数校验 R01/R02 | design 5.1.3.1 | ✅ | `@NotBlank` + `@Size` 拦截 name/description，映射 TODO_001/TODO_002 |
| 3 | 租户校验 R04 | design 5.1.3.1 | ✅ | `StringUtils.hasText(tenantId)`，缺失抛 TODO_003 |
| 4 | 事务/写入结果 R05 | design 5.1.3.1 异常场景 | ✅（本轮修复） | 受影响行数非 1 与自增主键未回填均视为落库异常，抛 TODO_500 |
| 5 | 时间字段 | design 5.1.3.1 / 6.5、编码规范 | ✅（本轮修复） | `LocalDateTime.now(ZoneId.of("Asia/Shanghai"))`，与 `application.yml` 时区对齐，输出 `yyyy-MM-dd HH:mm:ss` |
| 6 | 错误码与 HTTP 状态 | design 5.0 | ✅ | TODO_001~003 返回 200，TODO_500 返回 500，错误码集中定义 |
| 7 | SQL 参数化 | docs/ARCHITECTURE.md 安全约束 | ✅ | MyBatis 全部 `#{}`，无 `${}` |
| 8 | 分层依赖 | docs/ARCHITECTURE.md | ✅ | controller → service → dao 单向依赖 |
| 9 | 日志 | design 6.5 | ✅ | SLF4J 占位符，记录 name/tenantId/id，不打印完整 description |
| 10 | 单元测试 | 仓库既有测试规范 | ✅（本轮补充） | 新增主键未回填异常路径用例；既有正常/边界/异常路径保持有效 |

### L2 动态验证

| 验证项 | 状态 | 说明 |
|--------|:----:|------|
| 编译验证 | ⚠️ 跳过 | 环境无 `mvn` 命令，且本地无依赖仓库（`~/.m2` 不存在），无法执行 Maven 构建 |
| 单测验证 | ⚠️ 跳过 | 同上 |

> [降级说明] 按任务防超时与降级协议，构建/测试环境不可用时切换为静态代码审查：已核对改动分支、边界条件与类型一致性（`ZoneId` 导入、`getId()` 返回值判空、测试 Mock 主键回填顺序）。

---

## 变更清单

- `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java`
  - 补齐 R05：自增主键未回填（`id == null`）时抛出 `BusinessException(TODO_500)`
  - 时间写入显式使用 Asia/Shanghai 时区
- `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java`
  - 新增 `should_throwBusinessException_when_generatedIdIsNotBackfilled`
  - 描述为空用例同步回填主键，匹配新增校验
