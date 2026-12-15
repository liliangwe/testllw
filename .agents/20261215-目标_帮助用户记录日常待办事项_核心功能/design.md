> **文档元信息**
>
> | 项目 | 内容 |
> |------|------|
> | 文档版本 | v1.0 |
> | 作者 | AiWork |
> | 创建日期 | 2026-12-15 |
> | 需求来源 | 任务输入：目标帮助用户记录日常待办事项；核心功能：新增待办事项；任务信息：事项名称和描述 |
> | 评审状态 | 已自审 |

# 待办事项管理系统 系分设计

## 1. 需求与范围

### 背景与目标

面向内部用户，提供日常待办事项的记录能力。本期最小闭环仅包含「新增待办事项」：用户提交事项名称与描述，系统持久化一条待办事项记录并返回创建结果。查询、更新、删除等能力不在本期范围，后续按需扩展。

### 核心功能

| 编号 | 功能点 | 优先级 | PRD 原始描述/章节 | 备注 |
|------|--------|--------|-------------------|------|
| F01 | 新增待办事项 | P0 | 目标：帮助用户记录日常待办事项。核心功能：新增待办事项。任务信息：事项名称和描述。 | 最小闭环核心，创建一条待办事项记录 |

### 约束与非功能要求

| 类型 | 约束 | 来源 |
|------|------|------|
| 目标用户 | 内部用户 | 需求 |
| 最小闭环 | 仅创建，不含查询/更新/删除 | 需求 |
| 技术栈 | Java 17 + Spring Boot + MyBatis（仓库现状） | 仓库 |
| 存储 | MySQL（开发/测试使用 H2 MySQL 兼容模式） | 仓库 |
| 性能 | 低并发，内部使用 | 假设：内部用户量小 |

### 排除范围

- 不包含待办事项的查询、列表、编辑、删除功能
- 不包含用户登录/注册实现（假设：复用现有内部认证体系）
- 不包含待办事项分类、标签、优先级
- 不包含截止日期、提醒、通知
- 不包含多人协作与任务分配
- 不包含待办事项状态流转（当前无状态字段）

### 需求功能清单与优先级

| 编号 | 功能点 | 优先级 | PRD 原始描述/章节 | 备注 |
|------|--------|--------|-------------------|------|
| F01 | 新增待办事项 | P0 | 目标：帮助用户记录日常待办事项。核心功能：新增待办事项。任务信息：事项名称和描述。 | 创建一条待办事项记录 |

### 假设与待确认项

| 编号 | 假设/待确认内容 | 当前假设 | 确认状态 |
|------|-----------------|----------|----------|
| A01 | 用户认证方式 | 复用现有内部认证体系，本期不实现登录；由统一认证拦截器写入登录上下文并透传租户信息 | 待确认 |
| A02 | 租户隔离 | 默认采用 tenant_id 字段实现多租户隔离，请求头 X-Tenant-Id 承载租户信息 | 待确认 |
| A03 | 字段长度限制 | 事项名称最长 200 字符且必填；事项描述选填、最长 2000 字符 | 待确认 |
| A04 | 待办事项是否有状态 | 默认无状态（仅记录名称与描述），后续可扩展 | 待确认 |
| A05 | 设计模式判定 | 仓库已存在同主题历史系分文档（20261014）与对应当前实现，本次为增量基线文档，内容与现状实现对齐 | 已确认 |

---

## 2. 架构与模块

### 功能架构

```mermaid
graph TB
    subgraph appName[待办事项管理系统]
        subgraph interactionLayer[交互层]
            WebConsole[Web 控制台 oneapi]
        end

        subgraph coreServiceLayer[核心服务层]
            subgraph todoModule[待办事项模块 todo]
                CreateTodo[新增待办事项 F01]
            end
        end
    end

    Client[内部用户] -->|HTTPS oneapi| WebConsole
    WebConsole -->|JVM| CreateTodo
```

- **交互层说明**：Web 控制台通过 oneapi（`/api` 前缀）接收内部用户请求，由 `TodoController` 承载。
- **核心服务层说明**：待办事项模块负责待办事项的创建，当前仅包含新增功能，对应 `TodoService` 与 `TodoServiceImpl`。
- **扩展/集成层说明**：本期无外部系统集成。

**模块清单**

| 模块 | 职责 | 依赖 |
|------|------|------|
| 待办事项模块（todo） | 待办事项的创建与记录 | MySQL 数据库 |

**分层依赖约束（与 `docs/ARCHITECTURE.md` 一致）**

| 分层 | 包路径 | 职责 |
|------|--------|------|
| Web 层 | `com.example.todo.controller` | REST 接口、入参校验、登录上下文透传 |
| Service 层 | `com.example.todo.service` / `service.impl` | 业务规则校验、实体组装、DTO 转换 |
| DAO 层 | `com.example.todo.dao`（`entity` / `mapper`） | 数据库读写（MyBatis） |
| 模型层 | `com.example.todo.model`（`request` / `dto`） | 请求对象、数据传输对象 |
| 公共层 | `com.example.todo.common`（`constant` / `exception`） | 错误码常量、统一出参、业务异常、全局异常处理 |

依赖方向：controller → service → dao 单向依赖；模型层与公共层可被各层依赖，禁止反向依赖与循环依赖。

### 应用集成架构

```mermaid
flowchart TB
    user[内部用户浏览器]

    subgraph app[待办事项管理系统]
        WebConsole[Web 控制台 TodoController]
        CoreServices[核心服务层 TodoService]
        Mapper[DAO 层 TodoItemMapper]
    end

    subgraph middleware[中间件服务]
        DB[(MySQL 数据库)]
    end

    user -->|HTTPS oneapi| WebConsole
    WebConsole -->|JVM| CoreServices
    CoreServices -->|JVM| Mapper
    Mapper -->|JDBC| DB
```

**集成关系说明：**

| 调用方 | 被调用方 | 协议 | 接口类型 | 说明 |
|--------|----------|------|----------|------|
| 内部用户浏览器 | 待办事项系统 Web 控制台 | HTTPS | oneapi REST | 用户提交新增待办事项请求 |
| Web 控制台 | 核心服务层 | JVM 方法调用 | 内部接口 | 参数校验后调用 `TodoService.createTodo` |
| 应用核心服务层 | MySQL 数据库 | JDBC（MyBatis） | SQL | 写入 `todo_item` 表并回填自增主键 |

### 部署架构

```mermaid
graph TB
    subgraph deployment[部署架构]
        subgraph lbLayer[负载均衡层]
            LB[负载均衡 Nginx/SLB]
        end

        subgraph appLayer[应用层]
            Instance1[应用实例 A]
            Instance2[应用实例 B]
        end

        subgraph dataLayer[数据层]
            DBMaster[(MySQL 主库)]
        end
    end

    Client[内部用户] --> LB
    LB --> Instance1
    LB --> Instance2
    Instance1 --> DBMaster
    Instance2 --> DBMaster
```

**部署说明：**
- **负载均衡层**：Nginx/SLB，分发用户请求到应用实例。
- **应用层**：2 副本（默认），支持水平扩展；无本地状态，会话由统一认证体系承载。
- **数据层**：MySQL 主库；内部用户场景数据量小，无需读写分离；后续数据量增长可按 tenant_id 分片。

**架构选型：**

| 方案 | 描述 | 优势 | 劣势 |
|------|------|------|------|
| 单体 Spring Boot（推荐） | 单应用，Controller–Service–DAO | 简单，部署方便，符合最小闭环 | 扩展性有限 |
| 微服务 Spring Cloud | 拆分为独立服务 | 独立扩展、解耦 | 过度设计，运维复杂度高 |

**推荐**：单体 Spring Boot。理由：最小闭环仅一个创建功能，无复杂业务与外部集成，单体架构足够且符合「最小闭环」原则，后续可平滑演进。

---

## 3. 数据模型与存储

### 实体清单

| 实体名称 | 实体说明 | 所属模块 | 与其他实体的关系 |
|----------|----------|----------|-----------------|
| TodoItem（表 `todo_item`） | 待办事项记录，存储事项名称、描述及租户/时间系统字段 | todo | 当前版本无关联实体 |

### 实体关系图

```mermaid
erDiagram
    TodoItem {
    }
```

> 当前仅有一个实体，无实体间关系；字段级定义见 5.1.1 表结构设计。

### 模型说明

- `TodoItem` 是待办事项的唯一实体，记录事项名称、事项描述，以及租户 ID、创建时间、修改时间等系统字段。
- 当前版本无用户实体等关联实体，后续扩展时可建立关联。
- 采用 `tenant_id` 实现租户隔离，确保不同租户数据相互隔离。
- 实体与数据表的命名遵循 `references/db.md`：全小写下划线，主键单列自增，不使用外键、enum、timestamp。

### 缓存/MQ

本项不适用，原因：当前最小闭环仅有创建写入，无高并发读取与异步解耦需求，不引入缓存或 MQ。

---

## 4. 接口设计

### 4.1 oneapi（Web 控制台接口）

| 编号 | 接口名称 | 方法 | 路径 | 所属模块 |
|------|----------|------|------|----------|
| W01 | 新增待办事项 | POST | /api/todo | 待办事项模块（todo） |

### 4.2 OpenAPI（对外接口）

本项不适用，原因：仅面向内部用户，通过 oneapi 即可满足需求，无需对外暴露 OpenAPI。

### 4.3 内部接口（Service 层）

| 编号 | 接口名称 | 类 | 方法签名 |
|------|----------|------|----------|
| S01 | 新增待办事项 | TodoService | TodoItemDTO createTodo(CreateTodoRequest request, String tenantId) |
| S02 | 新增待办事项持久化 | TodoItemMapper | int saveTodoItem(TodoItemDO todoItemDO) |

### 4.4 集成接口（Integration 层）

本项不适用，原因：本期无外部系统集成需求，无集成调用客户端。

---

## 5. 功能模块设计

### 全局约定

**错误码格式**：`{MODULE}_{SEQ}`

| 模块 | 错误码前缀 | 定义位置 |
|------|------------|----------|
| 待办事项模块 | TODO | `com.example.todo.common.constant.TodoErrorCode` |

**通用出参结构（`ApiResponse<T>`）：**

| 字段 | 类型 | 描述 |
|------|------|------|
| code | String | 结果码，`SUCCESS` 表示成功，其余为错误码 |
| msg | String | 提示信息 |
| data | Object | 业务数据，可为 null |

**HTTP 状态码约定：**
- 业务规则类异常（TODO_001 ~ TODO_003）返回 HTTP 200，由响应体错误码承载语义。
- 系统级异常（TODO_500，含 `DataAccessException` 与未预期异常）返回 HTTP 500，便于监控告警。

### 5.1 待办事项模块（todo）

#### 5.1.1 表结构设计

##### 5.1.1.1 todo_item（待办事项表）

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | bigint | PK, 自增, NOT NULL | - | 系统自增主键 |
| tenant_id | varchar(32) | NOT NULL | - | 租户 ID，用于多租户隔离 |
| name | varchar(200) | NOT NULL | - | 事项名称 |
| description | varchar(2000) | NULL | NULL | 事项描述 |
| gmt_create | datetime | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| gmt_modified | datetime | NOT NULL | CURRENT_TIMESTAMP | 修改时间 |

**索引：**
- PK: `pk_todo_item` (id)
- IDX: `idx_todo_item_tenant_id` (tenant_id)
- IDX: `idx_todo_item_gmt_create` (gmt_create)

**设计说明：**
- 遵循 db.md 规范：全小写 + 下划线命名，主键为单列自增整型，不使用外键、存储过程、视图、触发器、enum、timestamp。
- 同一列的命名与类型在各表保持一致；预留 gmt_create / gmt_modified 标准字段。
- `tenant_id` 支持租户隔离，并为后续按租户查询建立索引。
- `name` 必填、最大 200 字符；`description` 选填、最大 2000 字符，与接口校验规则一致。
- 表满足第一范式，字段无歧义；无冗余字段，满足第二、第三范式。
- 当前数据量预期远低于 500 万行，暂不分区。

##### 5.1.1.2 枚举与常量定义

本模块无枚举/常量定义（待办事项当前无状态/类型等有限值字段）。

#### 5.1.2 接口详细设计

##### W01 新增待办事项

- **URI**: `POST /api/todo`
- **描述**: 创建一个新的待办事项，记录事项名称和描述。
- **请求头**:

| 参数名称 | 类型 | 是否必填 | 描述 |
|----------|------|----------|------|
| X-Tenant-Id | String | 是 | 租户 ID，由统一认证拦截器写入登录上下文后透传；缺失时返回 TODO_003 |

- **入参（请求体 `CreateTodoRequest`）**:

| 参数名称 | 类型 | 是否必填 | 描述 |
|----------|------|----------|------|
| name | String | 是 | 事项名称，非空，最长 200 字符 |
| description | String | 否 | 事项描述，最长 2000 字符 |

- **出参（`ApiResponse<TodoItemDTO>`）**:

| 参数名称 | 类型 | 描述 |
|----------|------|------|
| code | String | 结果码，成功为 SUCCESS |
| msg | String | 提示信息，成功为 SUCCESS |
| data | Object | 创建的待办事项 |
| data.id | Long | 待办事项 ID（自增主键） |
| data.name | String | 事项名称 |
| data.description | String | 事项描述 |
| data.gmtCreate | String | 创建时间，格式 yyyy-MM-dd HH:mm:ss |

- **错误码**:

| 错误码 | HTTP 状态码 | 说明 |
|--------|-------------|------|
| SUCCESS | 200 | 操作成功 |
| TODO_001 | 200 | 参数校验失败：事项名称为空或超长 |
| TODO_002 | 200 | 参数校验失败：描述内容超长 |
| TODO_003 | 200 | 获取租户信息失败 |
| TODO_500 | 500 | 系统内部错误 |

- **业务规则**:
  - R01：`name` 不能为空，且长度不超过 200 字符，否则返回 TODO_001。
  - R02：`description` 长度不超过 2000 字符，否则返回 TODO_002。
  - R03：`tenant_id` 必须来自由登录上下文透传的 `X-Tenant-Id` 请求头，缺失时返回 TODO_003。
  - R04：创建成功后返回完整待办事项信息（含自增 ID 与创建时间）。

- **请求示例**:
```json
{
  "name": "完成系分设计文档",
  "description": "完成待办事项模块的系分设计并输出 design.md"
}
```

- **响应示例（成功）**:
```json
{
  "code": "SUCCESS",
  "msg": "SUCCESS",
  "data": {
    "id": 1,
    "name": "完成系分设计文档",
    "description": "完成待办事项模块的系分设计并输出 design.md",
    "gmtCreate": "2026-12-15 10:00:00"
  }
}
```

- **响应示例（参数校验失败）**:
```json
{
  "code": "TODO_001",
  "msg": "事项名称不能为空",
  "data": null
}
```

- **响应示例（租户缺失）**:
```json
{
  "code": "TODO_003",
  "msg": "获取租户信息失败",
  "data": null
}
```

#### 5.1.3 子功能详细设计

##### 5.1.3.1 新增待办事项（F01）

- **处理时序图**

```mermaid
sequenceDiagram
    participant C as 内部用户
    participant Ctrl as TodoController
    participant Svc as TodoServiceImpl
    participant Mapper as TodoItemMapper
    participant DB as MySQL

    C->>+Ctrl: POST /api/todo (X-Tenant-Id, {name, description})
    Ctrl->>Ctrl: @Valid 参数校验（R01/R02）
    alt 参数校验失败
        Ctrl-->>C: 返回 TODO_001/TODO_002（HTTP 200）
    else 参数校验通过
        Ctrl->>+Svc: createTodo(request, tenantId)
        Svc->>Svc: 校验 tenantId 非空（R03）
        alt tenantId 为空
            Svc-->>-Ctrl: 抛出 BusinessException(TODO_003)
            Ctrl-->>C: 返回 TODO_003（HTTP 200）
        else tenantId 有效
            Svc->>Svc: 组装 TodoItemDO（name/description/tenantId/gmtCreate/gmtModified）
            Svc->>+Mapper: saveTodoItem(todoItemDO)
            Mapper->>+DB: INSERT INTO todo_item，回填自增 id
            DB-->>-Mapper: 影响行数 1
            Mapper-->>-Svc: affectedRows
            Svc->>Svc: 校验 affectedRows == 1
            Svc-->>-Ctrl: 返回 TodoItemDTO
            Ctrl-->>-C: 响应 SUCCESS + data（HTTP 200）
        end
    end
```

**业务规则：**

| 规则编号 | 规则描述 | 校验时机 | 不满足时的处理 |
|----------|----------|----------|--------------|
| R01 | 事项名称不能为空，且长度不超过 200 字符 | 创建时（Controller 入参校验） | 返回错误码 TODO_001，提示"事项名称不能为空"或"事项名称长度不能超过200字符" |
| R02 | 事项描述长度不超过 2000 字符 | 创建时（Controller 入参校验） | 返回错误码 TODO_002，提示"事项描述长度不能超过2000字符" |
| R03 | tenant_id 必须来自登录上下文透传，非空 | 创建时（Service 业务校验） | 返回错误码 TODO_003，提示"获取租户信息失败" |
| R04 | 创建成功后返回完整待办事项信息（含自增 ID、创建时间） | 创建成功后 | 持久化影响行数不为 1 时返回 TODO_500 |

**异常场景：**

| 异常场景 | 处理方式 |
|----------|----------|
| 请求体参数校验失败（name 为空/超长） | 全局异常处理 `MethodArgumentNotValidException` 按字段映射返回 TODO_001（HTTP 200） |
| 请求体参数校验失败（description 超长） | 字段映射返回 TODO_002（HTTP 200） |
| 未获取到租户信息（X-Tenant-Id 缺失或为空白） | Service 抛出 `BusinessException(TODO_003)`，返回 TODO_003（HTTP 200） |
| 数据库连接失败 / INSERT 异常 | `DataAccessException` 处理器返回 TODO_500（HTTP 500） |
| 插入受影响行数不为 1 | Service 记录错误日志并抛出 `BusinessException(TODO_500)`，返回 TODO_500（HTTP 500） |
| 其他未预期异常 | 兜底 `Exception` 处理器返回 TODO_500（HTTP 500） |

> 事务说明：新增操作为单表单条 INSERT，无跨表写入，无需声明事务；失败时该条记录不会写入，天然保证一致性。

**并发控制：**

- 并发场景：创建操作为纯写入，每次调用独立 INSERT，不修改共享记录。
- 控制策略：无并发冲突风险，原因：每条新增均生成全新记录，无共享状态更新，无需悲观/乐观锁、分布式锁或幂等键。若用户重复提交将产生多条记录，符合「每次创建一条待办」的语义。

**状态机设计：**

本项不适用，原因：当前版本待办事项无状态字段，仅记录名称与描述，不存在状态流转。

**技术选型方案对比：**

| 方案 | 描述 | 优势 | 劣势 |
|------|------|------|------|
| Spring Boot + MyBatis（推荐） | 使用 MyBatis XML Mapper 持久化 | SQL 可控、与仓库现状及 dtazziboot 技术体系一致 | XML 配置略繁琐 |
| Spring Boot + JPA | 使用 JPA/Hibernate 作为 ORM | 自动建表，减少样板代码 | 复杂查询性能调优成本高，与现有代码不一致 |

**推荐**：Spring Boot + MyBatis。理由：仓库已按 MyBatis 实现，SQL 完全可控，便于后续扩展查询能力，符合现有架构惯例。

**模块自检：**

| 对账项 | 是否覆盖 |
|--------|----------|
| F01 新增待办事项 | ✅ 时序图 + 接口定义 + 业务规则 |
| todo_item 表结构 | ✅ 字段、索引、设计说明完整 |
| 错误码定义 | ✅ TODO_001 ~ TODO_500 |
| 异常场景 | ✅ 6 类异常场景全覆盖 |
| 并发控制 | ✅ 结论：无风险 |
| 状态机 | ✅ 不适用及原因 |
| 过度设计检查 | ✅ 无缓存/MQ/分布式锁等冗余设计 |

---

## 6. 非功能性需求设计

### 6.1 高可用性

- 服务多副本部署（默认 2 副本），通过负载均衡分发请求，无单点。
- 依赖仅 MySQL：数据库不可用时返回统一错误码 TODO_500，不阻塞进程，恢复后服务自动可用。
- 无外部系统依赖，不存在级联故障风险。
- 应用实例无本地状态，任一实例故障可由负载均衡摘除。

### 6.2 可扩展性

- 应用层支持水平扩展：新增实例后由负载均衡自动接入。
- 数据层：当前单库单表；后续数据量增长可按 `tenant_id` 分库分表。
- 功能层：分层清晰（Controller–Service–DAO），新增查询/更新/删除功能可在同模块内按相同模式扩展；后续可演进为微服务。

### 6.3 稳定性/可靠性

- 创建操作为单条原子 INSERT，无分布式事务需求。
- 边界场景：`name` 为空或超长、`description` 超长均在参数校验层拦截，不会到达数据库。
- 边界场景：`X-Tenant-Id` 缺失在 Service 层拦截，返回 TODO_003。
- 边界场景：并发创建无冲突，每条记录独立 INSERT。
- 数据一致性：`tenant_id`、`name`、`description` 与表字段约束一致，避免数据库层失败。

### 6.4 安全性设计

#### 6.4.1 账户系统方案

假设：复用现有内部认证体系（如 antbuservice / buc / IAM），本期不单独实现登录、注册。租户信息由统一认证拦截器解析后通过请求上下文透传至接口。

#### 6.4.2 授权与访问控制

##### 6.4.2.1 是否实现水平权限检查

本期为纯新增，无既有资源读取；所有新增记录强制写入当前登录上下文的 `tenant_id`，从写入侧保证租户隔离。后续查询/更新接口需按 `tenant_id` 进行水平权限校验。

##### 6.4.2.2 是否实现垂直权限检查

本项不适用，原因：仅创建功能，所有内部用户均可创建自己的待办事项，暂无角色权限区分。

##### 6.4.2.3 是否检查登录态

由统一认证全局拦截器检查登录态，未登录请求返回 401；`/api/todo` 不在白名单中。

#### 6.4.3 数据防护方案

##### 6.4.3.1 是否对敏感数据加密存储

本项不适用，原因：待办事项的 `name`、`description` 为普通业务数据，非个人敏感信息。

##### 6.4.3.2 是否对敏感数据展示进行脱敏

本项不适用，原因：接口不返回敏感数据，无脱敏需求。日志仅记录事项名称与租户 ID，不记录完整请求敏感信息。

#### 6.4.4 通用安全防护

- SQL 注入：MyBatis 使用 `#{}` 预编译参数绑定，禁止 `${}` 拼接。
- 入参校验：使用 Jakarta Validation（`@NotBlank`、`@Size`），在 Controller 层拦截非法输入。
- 异常信息：返回给前端的错误消息为固定文案，不暴露堆栈与数据库细节。

### 6.5 监控/统计/日志/告警

- 接口日志：Controller 记录新增请求（name、tenantId）与成功响应（id、tenantId），Service 记录失败与成功结果。
- 异常日志：参数校验失败记录 warn 日志；数据库异常与未预期异常记录 error 日志（含异常堆栈）。
- 告警：TODO_500 / HTTP 500 出现时触发告警。
- 慢查询：数据库慢查询阈值设置为 200ms，通过数据库监控采集。

---

## 7. 变更三板斧

### 7.1 可监控

| 监控点 | 埋点内容 | 告警条件 |
|--------|----------|----------|
| 新增待办事项接口 | 调用次数、成功/失败次数、处理耗时 | 失败率 > 1% 或 P99 耗时 > 500ms |
| 数据库写入 | INSERT 耗时、异常次数 | 异常次数 > 0 或 P99 耗时 > 200ms |
| 应用健康检查 | 服务存活状态 | 实例不可用 |

- 应用侧通过日志（Controller 请求/响应、Service 成功/失败、全局异常处理）承载埋点，可由日志采集链路聚合为监控指标。

### 7.2 可灰度

灰度方案对比：

| 方案 | 描述 | 优势 | 劣势 |
|------|------|------|------|
| 按租户 ID 后缀灰度（推荐） | 网关/拦截器按 tenant_id 规则分流到新版本 | 影响面可控，可随时扩大 | 需网关配置支持 |
| 直接全量发布 | 不设灰度直接上线 | 操作简单 | 异常影响面大 |

**推荐**：本期功能为纯新增（仅 INSERT，不影响已有功能），且仓库当前无网关灰度基础设施，选择直接全量发布；后续多租户功能扩张时可按 tenant_id 后缀灰度。理由：无存量调用方与数据依赖，灰度收益低。

### 7.3 可应急

| 应急措施 | 触发条件 | 操作方式 | 回滚风险 |
|----------|----------|----------|----------|
| 功能开关 | 创建接口异常率过高 | 配置中心关闭创建入口，返回统一提示"功能维护中" | 无风险：纯新增功能，关闭后不影响已有业务 |
| 发布包回滚 | 新版本出现严重缺陷 | 回滚到上一发布版本 | 无风险：新增表无其他依赖，回滚后表保留即可 |
| 数据/表处理 | 表结构异常 | 保留新表不删除（符合规范），代码回滚后不再写入 | 无风险：新表不影响旧版本代码 |

- 应急优先通过配置开关快速止血；发布包回滚作为兜底，回滚前确认无其他功能依赖本次新增表。
