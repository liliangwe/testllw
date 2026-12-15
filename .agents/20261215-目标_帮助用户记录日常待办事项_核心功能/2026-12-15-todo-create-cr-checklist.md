# Code Review Checklist

> **Change** 待办事项核心功能-新增待办事项 · **Branch/Commit** task/DEV-677dd36f-d3a9-11f1-a754-a1fe418a0aab-121b4347-116e-45da-85ab-62f9f55b1823 / cb3f8a0 · **Date** 2026-12-15 · **Reviewer** AI
>
> **Spec**: `.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/design.md` (v1.1)
>
> **Script pre-scan**: `bash references/script/scan-all-rules.sh src/main/java src/test/java`
>
> ```text
> === Step 4 Rule Scan (B/M/I + A/S/G) ===
> Targets: src/main/java src/test/java
> Engine:  ripgrep
>
> [P1] M016 — JavaTimeDefaultTimeZone: src/main/java/com/example/todo/service/impl/TodoServiceImpl.java:69
>
> === Summary: 1 findings (P0=0, P1=1, P2=0) | 52/222 rules scanned ===
> ```

## Step 1 — File List & Execution Queue

| # | File | Ownership | Status |
|---|------|-----------|--------|
| 1 | `src/main/java/com/example/todo/TodoApplication.java` | 启动类 | ✅ reviewed |
| 2 | `src/main/java/com/example/todo/common/ApiResponse.java` | 统一出参 | ✅ reviewed |
| 3 | `src/main/java/com/example/todo/common/constant/TodoErrorCode.java` | 错误码常量 | ✅ reviewed |
| 4 | `src/main/java/com/example/todo/common/exception/BusinessException.java` | 业务异常 | ✅ reviewed |
| 5 | `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java` | 全局异常处理 | ⚠️ reviewed with issues |
| 6 | `src/main/java/com/example/todo/controller/TodoController.java` | W01 接口 | ⚠️ reviewed with issues |
| 7 | `src/main/java/com/example/todo/dao/entity/TodoItemDO.java` | 数据对象 | ✅ reviewed |
| 8 | `src/main/java/com/example/todo/dao/mapper/TodoItemMapper.java` | 数据访问接口 | ✅ reviewed |
| 9 | `src/main/java/com/example/todo/model/dto/TodoItemDTO.java` | 出参 DTO | ✅ reviewed |
| 10 | `src/main/java/com/example/todo/model/request/CreateTodoRequest.java` | 入参请求对象 | ✅ reviewed |
| 11 | `src/main/java/com/example/todo/service/TodoService.java` | 服务接口 | ✅ reviewed |
| 12 | `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java` | 服务实现 | ⚠️ reviewed with issues |
| 13 | `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java` | 单元测试 | ⚠️ reviewed with issues |

Pending review = 0.

## Step 2 — Functional Check (REQ)

| REQ | Scenario | Result | Spec Evidence | Code Evidence |
|-----|----------|--------|---------------|---------------|
| REQ-F01 | R01 name 非空 | ✅ | design §5.1.3.1 R01 | `CreateTodoRequest.java:27`; `GlobalExceptionHandler.java:100-103` |
| REQ-F01 | R02 name ≤ 200 字符 | ✅ | design §5.1.3.1 R02 | `CreateTodoRequest.java:28` |
| REQ-F01 | R03 description ≤ 2000 字符 | ✅ | design §5.1.3.1 R03 | `CreateTodoRequest.java:32` |
| REQ-F01 | R04 tenant_id 来自登录上下文/透传，缺失 TODO_003 | ✅ | design §5.1.2 入参表、R04 | `TodoController.java:51`; `TodoServiceImpl.java:43-45` |
| REQ-F01 | 创建成功后返回完整待办事项 | ✅ | design §5.1.2 出参表 | `TodoServiceImpl.java:58,85-97` |
| REQ-F01 | 错误码 SUCCESS/TODO_001/TODO_002/TODO_003/TODO_500 | ✅ | design §5.1.2 错误码表 | `TodoErrorCode.java:14-35`; `GlobalExceptionHandler.java:36-89` |
| REQ-F01 | API POST /api/todo | ✅ | design §4.1 W01 | `TodoController.java:23,49` |
| REQ-F01 | 表结构 todo_item 6 字段 + 索引 | ✅ | design §5.1.1.1 | `TodoItemDO.java`; `TodoMapper.xml:6-10`; `schema.sql:4-16` |

## Step 3 — Readability Check

| Result | Notes |
|--------|-------|
| ✅ | A1–A7 全部通过，脚本无 A 类命中；所有文件 UTF-8、无 Tab、K&R 大括号、4 空格缩进、行宽 ≤120、命名规范、public 类/方法均有 Javadoc。 |

## Step 4 — Reliability Check

| Domain | Result | Notes |
|--------|--------|-------|
| Reliability G1–G17 | ⚠️ | G14.3 P1: `TodoServiceImpl.java:69` `LocalDateTime.now()` 未指定时区；G14.2 P1: `TodoController.java:51` 租户来自请求头；G16.2 P2 日志缺租户上下文；G16.1/G17.1 P2 无埋点/开关 |
| Security S1–S10 | ⚠️ | S1.1 ✅ SQL 全 `#{}`；S9.1 ✅ 账号密码环境变量注入；S9.2 ✅ 日志无敏感数据；S8.1 与 G14.2 同一租户透传权衡，按 P1 记录（系分假设 A01） |
| Bug Pattern B/M/I | ⚠️ | 脚本预扫命中 `M016` (`TodoServiceImpl.java:69`) P1；其余已扫无命中；LLM 复核无额外 P0/P1 命中 |

## Step 5 — Custom Extension Check

| Domain | Result | Notes |
|--------|--------|-------|
| Custom Extension U* | N/A | 自定义规则未启用（`customized-checklist.md` 仅含示例项） |

## Execution Notes

- 构建/测试验证：环境缺少 `mvn`（`timeout: failed to run command 'mvn': No such file or directory`），未执行构建与单测，降级为静态审查 + 预扫脚本。
- 覆盖率：13/13 Java 文件按序完成 Step 2 -> 3 -> 4 -> 5 检查。
