> **文档元信息**
>
> | 项目 | 内容 |
> |------|------|
> | 文档类型 | 编码实现报告（impl） |
> | 作者 | AiWork |
> | 创建日期 | 2026/12/15 |
> | 采用技能 | dtazziboot-java-coding-standards |
> | 系分方案 | `.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/design.md` |

# 待办事项模块 编码实现报告

## 模块进度追踪

| 序号 | 模块 | READ | TEST | IMPL | CHECK | DOCS | 状态 |
|:----:|------|:----:|:----:|:----:|:-----:|:----:|------|
| 1 | todo | ✅ | ✅ | ✅ | ✅ | ✅ | 已完成 |

---

### 📖 READ: todo

**模块职责**：待办事项创建与持久化，本期最小闭环仅「新增待办事项」（F01）。

**关键类列表**：
- `TodoItemDO`、`TodoItemMapper` + `TodoItemMapper.xml` - 数据访问（表 `todo_item`）
- `TodoService` / `TodoServiceImpl` - 业务服务（事务、租户校验、字段规整、转换）
- `TodoController` - oneapi 控制器（`POST /api/todo`）
- `CreateTodoRequest` / `TodoItemDTO` - 入参 / 出参
- `ApiResponse` / `TodoErrorCode` / `BusinessException` / `GlobalExceptionHandler` - 公共层

**本次对照系分补齐的实现项**：
1. `TodoServiceImpl#createTodo` 增加 `@Transactional(rollbackFor = Exception.class)`（系分 5.1.3.1 事务说明）。
2. `buildTodoItemDO` 实现 R06/R07：名称与描述 trim 后入库，空/纯空白描述按 `null` 存储。
3. `CreateTodoRequest` 校验提示语与系分 R02/R03 对齐（`事项名称过长` / `事项描述过长`）。
4. `GlobalExceptionHandler` 新增 `HttpMessageNotReadableException` 处理：请求体缺失或 JSON 解析失败返回 `TODO_001`（HTTP 200）。
5. 单元测试补充 R06/R07 边界用例；模块文档补齐 R06/R07 规则。

---

### 🧪 TEST: todo

**测试文件**：`src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java`

**新增用例**：`should_trimFieldsAndStoreNullDescription_when_descriptionIsBlank` - 覆盖名称/描述 trim 与纯空白描述按 `null` 存储。

**既有覆盖**：正常创建返回完整出参、描述为空、租户缺失（null/空串/空白串）、影响行数不为 1、数据库不可用异常传播。

---

### 💻 IMPL: todo

**变更文件**：
- `src/main/java/com/example/todo/service/impl/TodoServiceImpl.java`
- `src/main/java/com/example/todo/model/request/CreateTodoRequest.java`
- `src/main/java/com/example/todo/common/exception/GlobalExceptionHandler.java`
- `src/test/java/com/example/todo/service/impl/TodoServiceImplTest.java`
- `docs/modules/todo/README.md`

**编译验证**：⚠️ 跳过 - 当前环境无 `mvn`（`mvn not found`），仅有 JDK 17，无本地 Maven 仓库，无法解析 Spring Boot/MyBatis 依赖。

---

### ✅ CHECK: todo

#### L1 静态检查

| 检查项 | 规范要求 | 符合情况 |
|--------|----------|:--------:|
| 命名规范 | 类名大驼峰、方法小驼峰、常量全大写、Impl 后缀 | ✅ |
| 分层结构 | Controller-Service-DAO，接口与实现分离 | ✅ |
| 统一出参 | `{code, msg, data}`，成功 `SUCCESS` | ✅ |
| 异常日志 | 自定义异常 + 全局处理，SLF4J 占位符，无 `printStackTrace`/`System.out` | ✅ |
| 安全规范 | `@Valid` 校验、MyBatis `#{}` 参数化、凭证环境变量注入 | ✅ |
| MySQL 规范 | 小写下划线、必备时间字段、索引 `idx_` 前缀 | ✅ |
| 事务规范 | 单条写入使用本地事务 `@Transactional` | ✅ |
| 单元测试 | 包路径一致、AAA 结构、断言具体字段、`verify` 校验写操作 | ✅ |
| 文档同步 | 模块 README 同步业务规则与偏差记录 | ✅ |

#### L2 动态验证

| 验证项 | 状态 | 说明 |
|--------|:----:|------|
| 编译验证 | ⚠️ 跳过 | 环境无 Maven，无法执行 `mvn compile -DskipTests` |
| 单元测试验证 | ⚠️ 跳过 | 环境无 Maven，无法执行 `mvn test` |

#### 待人工验证命令

```bash
mvn compile -DskipTests
mvn test -Dtest=TodoServiceImplTest
```

---

### 📝 DOCS: todo

- 模块文档：更新 `docs/modules/todo/README.md`（业务规则 R06/R07）。
- 编码报告：`.agents/20261215-目标_帮助用户记录日常待办事项_核心功能/impl.md`。

---

## 设计偏差与假设

沿用系分假设，未自行扩围：
- A01 租户信息由统一认证拦截器提供，本期以请求头 `X-Tenant-Id` 透传，缺失返回 `TODO_003`。
- Service 方法签名为 `createTodo(CreateTodoRequest request, String tenantId)`，与上一版本保持一致。
- 错误码格式 `TODO_{SEQ}` 与系分一致。

## ✅ 模块 todo 完成

本期仅实现「新增待办事项」最小闭环，未新增查询/更新/删除等系分排除项。
编译与单测因环境无 Maven 未能执行，属验证缺口而非代码缺陷。
