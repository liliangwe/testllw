# 问题修复与编码规范检查报告

> **模块**: todo · **日期**: 2026-12-15 · **阶段**: review / Issue Fix · **审查者**: AI
> **交叉引用**: [cr_report.md](./cr_report.md) · [2026-12-15-todo-create-cr-checklist.md](./2026-12-15-todo-create-cr-checklist.md) · [design.md](./design.md) · [impl.md](./impl.md)
> **规范来源**: `dtazziboot-java-coding-standards`（当前环境未安装，按任务要求加载同仓可用的 `aiwork-coding-standards` 服务端编码规范执行）

---

## 1. 修复清单

| 级别 | 问题 | 位置 | 处理 |
|------|------|------|------|
| P1 | G14.3 / M016 `LocalDateTime.now()` 依赖 JVM 默认时区 | `TodoServiceImpl.java:69` | ✅ 已修复：引入 `BUSINESS_ZONE_ID = ZoneId.of("Asia/Shanghai")`，使用 `LocalDateTime.now(BUSINESS_ZONE_ID)`，与 `application.yml` 中 `serverTimezone=Asia/Shanghai`、`spring.jackson.time-zone: GMT+8` 对齐；补充回归单测 `should_writeTimeInBusinessZone_when_createTodo`。 |
| P1 | G14.2 租户 ID 取自用户可控请求头 `X-Tenant-Id` | `TodoController.java:51` | ⏸ 按系分假设 A01/A02 保留：本期不实现认证，租户由请求头占位透传；接入统一认证拦截器后改为从登录上下文取值（非本期可修复项）。 |
| P2 | G16.2 参数校验失败日志缺请求上下文 | `GlobalExceptionHandler.java:61` | ✅ 已修复：`handleMethodArgumentNotValidException` 注入 `HttpServletRequest`，日志补充 `tenantId`。 |
| P2 | A5 死常量 `FIELD_DESCRIPTION` 未引用 | `CreateTodoRequest.java:18` | ✅ 已修复：删除未被引用的常量，保持 `resolveValidationErrorCode` 现有映射行为不变。 |
| P2 | G11.2 缺少 Web/DAO 层测试 | `src/test` | ⏸ 未处理：本环境无 `mvn`/`gradle` 且无依赖缓存，新增切片/集成测试无法编译验证；现有 Service 单测与 H2 测试配置保留，建议具备构建环境后补充。 |
| P2 | G16.1 监控埋点 / G17.1 应急开关 / S8.1 认证 / S8.3 自增 ID | 全局 | ⏸ 系分本期范围外/设计已规划，未越界改动。 |

---

## 2. 规范符合性复核

| # | 检查域 | 检查项 | 结果 | 说明 |
|---|--------|--------|:----:|------|
| 1 | 日期时间 | 显式时区，不依赖 JVM 默认时区 | ✅ | `ZoneId.of("Asia/Shanghai")` |
| 2 | 异常日志 | 异常路径携带定位上下文且不吞异常 | ✅ | 校验失败日志含 `tenantId`，无敏感信息 |
| 3 | 常量 | 无未使用常量/死代码 | ✅ | 删除 `FIELD_DESCRIPTION` |
| 4 | 命名/格式 | 大驼峰/小驼峰/常量大写，4 空格缩进，import 分组有序 | ✅ | 改动文件均符合 |
| 5 | 测试 | 缺陷修复补充回归用例 | ✅ | 新增时区口径单测；断言使用 AssertJ |
| 6 | 接口契约 | 路径、入出参、错误码、HTTP 状态码与系分一致 | ✅ | 未改变对外契约 |
| 7 | SQL 安全 | 参数化 `#{}`，无拼接 | ✅ | 未改动 Mapper XML |
| 8 | 依赖/构建 | 不新增依赖、不改构建配置 | ✅ | — |

---

## 3. 验证说明

- 环境检查：`mvn`/`gradle` 不存在，`~/.m2` 无缓存，仅有 JDK 17，无法执行编译与单元测试。
- 已执行：静态代码复核（签名、import、注解、断言、日志参数）。
- 未执行：`mvn test` 等动态验证；新增单测编译与执行风险待有构建环境后确认。
- 视觉验证：不涉及图像产物。
