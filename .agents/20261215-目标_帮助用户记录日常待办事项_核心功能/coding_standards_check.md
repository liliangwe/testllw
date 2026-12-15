# 编码规范检查与问题修复报告

> **模块**: todo · **阶段**: Issue Fix（review） · **日期**: 2026-12-15 · **技能**: dtazziboot-java-coding-standards v1.1.0
> **依据**: [cr_report.md](./cr_report.md) · [2026-12-15-todo-create-cr-checklist.md](./2026-12-15-todo-create-cr-checklist.md) · [design.md](./design.md)

---

## 问题修复清单

| 优先级 | 问题编号 | 位置 | 修复内容 | 状态 |
|--------|----------|------|----------|:----:|
| P1 | M016 / G14.3 / G14.4 | `TodoServiceImpl.java:30,71` | 新增业务统一时区常量 `BUSINESS_ZONE_ID = ZoneId.of("Asia/Shanghai")`；`LocalDateTime.now(BUSINESS_ZONE_ID)` 显式指定时区；`DATE_TIME_FORMATTER` 绑定同一时区 | ✅ |
| P1 | G14.2 / S8.1 / 系分 A01 | `docs/modules/todo/README.md`、`design.md` 假设 A01 与 6.4.2.1 | 明确过渡约束：`X-Tenant-Id` 仅为内部联调透传；接入统一认证拦截器改写租户上下文前不得扩展查询/更新/删除接口，查询类接口上线前必须完成接入 | ✅（设计假设仍待最终确认） |
| P2 | A7 | `TodoServiceImpl.java:47`、`TodoServiceImplTest.java:68,144`、`docs/modules/todo/README.md:15` | 对齐业务规则编号：租户校验 R05、返回完整出参 R04 | ✅ |
| P2 | G11.3 | `TodoServiceImpl.java`（`createTodo`/`buildTodoItemDO` Javadoc） | 显式声明入参须经 Web 层 JSR-303 校验的契约，明确 R01/R02 校验边界 | ✅ |
| P2 | 异常码语义 | `GlobalExceptionHandler.java:115-119` | `resolveValidationErrorCode` 改为按 `description` 精准映射 TODO_002，其余（含 `fieldError == null` 的未识别字段）统一映射 TODO_001，与通用提示 `MSG_PARAM_INVALID` 语义一致 | ✅ |
| P2 | G16.1 | `TodoServiceImpl.java` | 监控指标埋点依赖系分 7.1 规划的 AOP/监控平台能力，本期无对应基础设施，保持日志观测并记录为后续事项 | ⏭️ 未在本次实现 |

---

## CHECK: todo（Issue Fix 后复核）

#### L1 Static Check

| 检查项 | 规范要求 | 符合情况 |
|--------|----------|:--------:|
| 命名规范 | 类名大驼峰、方法小驼峰、常量 UPPER_SNAKE_CASE | ✅ |
| 日期时间 | 推荐 `LocalDateTime` + `DateTimeFormatter`；显式指定时区，避免默认时区依赖 | ✅ |
| 注释规范 | 注释与代码同步，Javadoc 描述参数与契约 | ✅ |
| 异常日志 | 自定义异常 + 全局处理，SLF4J 占位符，日志级别正确 | ✅ |
| 安全规范 | 入参 `@Valid`、MyBatis `#{}` 参数化、敏感信息不落日志 | ✅ |
| 单元测试 | 既有测试同步规则编号注释；核心分支覆盖保持 | ✅ |
| 文档同步 | 模块 README 与系分假设过渡约束同步 | ✅ |

#### L2 Dynamic Verification

| Verification item | Status | Description |
|--------|:----:|------|
| Compilation verification | ⚠️ | 环境无 `mvn` 且无本地依赖仓库，无法执行 `mvn compile` |
| Unit test verification | ⚠️ | 同上，无法执行 `mvn test -Dtest=TodoServiceImplTest`；已人工复核变更语法与类型一致性 |

#### Pending Manual Verification

```bash
mvn compile -DskipTests
mvn test -Dtest=TodoServiceImplTest
```

**Issues found**: 已完成 P1/P2 可落地项修复；G16.1 指标埋点依赖平台基础设施，保留为后续事项；A01 的最终认证方式仍待业务确认。
