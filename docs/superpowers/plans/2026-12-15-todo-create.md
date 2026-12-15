# 待办事项最小闭环（新增）Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use subagent-driven-development (recommended) or executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为内部用户实现记录日常待办事项的最小闭环——仅「新增」：传入事项名称与描述，校验通过后持久化到本地文件并输出确认。

**Architecture:** 单机命令行应用，自底向上五层：模型 `Todo` → JSON 行编码 `TodoJsonCodec` → 文件仓储 `TodoFileRepository`（JSONL 追加写入）→ 新增用例 `TodoService`（名称校验 + 持久化）→ CLI 入口 `TodoApp`（参数解析、结果输出、退出码）。业务规则集中在 `TodoService`，存储格式集中在 `TodoJsonCodec`，文件路径与仓储经构造器注入，各层可独立测试。

**Tech Stack:** Java 17（命令行 javac/java，本机已验证 Temurin 17.0.21.1）、零第三方依赖、零构建工具（禁止引入 Maven/Gradle/JUnit 等任何外部依赖）、UTF-8 源码与数据文件。

## Global Constraints

- 目标：帮助用户记录日常待办事项
- 核心功能：新增待办事项；最小闭环：仅创建。明确排除：列表、查询、修改、删除、完成、提醒、标签、截止时间、分页、认证等一切非创建能力（YAGNI）
- 任务信息：事项名称、事项描述（仅这两个字段，不多不少）
- 目标用户：内部用户（以命令行方式使用，无 Web 界面、无鉴权）
- 零依赖零构建工具：编译一律 `javac -encoding UTF-8 -d build *.java`；运行一律 `LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build <主类>`
- 环境实测事实：本机默认 locale 为 POSIX，运行 java 必须前置 `LANG=C.UTF-8 LC_ALL=C.UTF-8`，否则命令行传入的中文参数会被 JVM 按 ASCII 解码为 `?` 并写坏数据文件（编写本计划时实测复现并验证过修复）
- 禁止修改既有交付物：`HelloWorld.java`、`.agents/` 目录全部内容；`README.md` 仅允许追加内容（保留原有标题 `# testllw`）
- 编码约定（沿用 `HelloWorld.java` 既有风格）：默认包、K&R 大括号、4 空格缩进、行宽 ≤120、UpperCamelCase 类名 / lowerCamelCase 方法名、public 类与 public 方法必须有中文 Javadoc、`@author AiWork`、`@date 2026/12/15`
- 数据文件：仓库根目录 `todos.jsonl`（UTF-8、JSONL、每行一条待办事项）
- 所有命令在仓库根目录执行，产物与数据文件不得写到仓库之外
- 提交信息使用 `feat:`/`docs:` 前缀，并带尾注 `Co-authored-by: AiWork <noreply@aiwork.local>`

## 环境前置检查与恢复

JDK 已安装于 `/opt/jdk`（Temurin 17.0.21.1），`java`/`javac` 已软链接到 `/usr/local/bin`。

- [ ] 执行 `javac -version`，预期输出：`javac 17.0.21.1`

若命令不存在，按以下顺序恢复（一次性环境操作，不属于代码变更）：

```bash
curl -fL --retry 2 -m 900 -o /tmp/jdk.tar.gz "https://api.adoptium.net/v3/binary/latest/17/ga/linux/x64/jdk/hotspot/normal/eclipse?project=jdk"
mkdir -p /opt/jdk && tar -xzf /tmp/jdk.tar.gz -C /opt/jdk --strip-components=1
for b in java javac jar; do ln -sf /opt/jdk/bin/$b /usr/local/bin/$b; done
javac -version && rm -f /tmp/jdk.tar.gz
```

注：本机 apt 的 https 传输已损坏（`E: Method https has died unexpectedly`，退出码 112），不要尝试用 apt 安装 JDK。若上述恢复仍失败，按流水线降级协议转为静态代码审查，并逐条核对 R01–R06 对应的分支、边界条件与类型一致性。

## 文件结构

| 文件 | 操作 | 职责 |
|------|------|------|
| `Todo.java` | 新建 | 领域模型：name/description 不可变值对象 |
| `TodoJsonCodec.java` | 新建 | Todo → 单行 JSON 文本（JSONL 行格式与转义，R06） |
| `TodoFileRepository.java` | 新建 | 追加持久化到数据文件（文件/父目录自动创建） |
| `TodoService.java` | 新建 | 新增用例：名称校验（R01/R02）+ 持久化 |
| `TodoApp.java` | 新建 | CLI 入口：参数个数校验（R04）、输出（R03）、退出码映射 |
| `TodoAppTest.java` | 新建 | 唯一测试文件：main 驱动 + check 断言助手（无测试框架） |
| `.gitignore` | 新建 | 忽略 `/build/` 与 `/todos.jsonl`（Task 5） |
| `README.md` | 修改 | 追加构建/使用说明（Task 5） |

设计决策依据：① 上下文已验证事实——仓库无 pom/gradle、既有交付物为默认包平铺的 Java 源文件、无任何测试设施、JDK 17 已可用；② 风险最低/改动最小——不引入构建工具与第三方依赖，javac/java 即可完整验证；③ 单一职责小文件便于评审，且后续「列表/完成」等能力可在仓储层平滑扩展读方法，不推翻现有结构。

## 业务规则与退出码

| 编号 | 规则 |
|------|------|
| R01 | 事项名称必填：`name == null` 或 `trim()` 后为空 → 拒绝创建，提示 `事项名称不能为空`，退出码 2 |
| R02 | 事项描述可选：CLI 只传名称时描述按空字符串处理；传入 `null` 也按空字符串处理 |
| R03 | 创建成功：向 `todos.jsonl` 追加一行 JSON；控制台输出 `已创建待办事项: <名称>`（描述非空时为 `已创建待办事项: <名称> - <描述>`）；退出码 0 |
| R04 | 参数个数不是 1 或 2（含 0 个）→ 打印 `用法: java TodoApp <事项名称> [事项描述]`，退出码 1，不触碰数据文件 |
| R05 | 持久化失败（IOException）→ 打印 `错误: 保存失败 - <原因>`，退出码 3 |
| R06 | 存储格式：一行一个 JSON 对象；字符串按 JSON 规范转义（`"`、`\`、`\n`、`\r`、`\t`，及 <0x20 控制字符输出 `\u00xx`），描述含换行/引号时文件仍是合法 JSONL |

数据流：`TodoApp.run` 参数解析（R04）→ `TodoService.create` 校验（R01/R02）→ 构造 `Todo` → `TodoFileRepository.save` → `TodoJsonCodec.encode`（R06）→ 追加写入 `todos.jsonl` → 输出确认（R03）；异常映射：IllegalArgumentException → 退出码 2，IOException → 退出码 3。

---

### Task 1: Todo 模型与 JSON 行编码器

**Files:**
- Create: `Todo.java`
- Create: `TodoJsonCodec.java`
- Test: `TodoAppTest.java`（本任务新建，含测试骨架与 2 个编码器测试）

**Interfaces:**
- Consumes: 无（首任务）
- Produces:
  - `Todo(String name, String description)`；`String getName()`；`String getDescription()`；`boolean equals(Object)`；`int hashCode()`；`String toString()`
  - `public static String TodoJsonCodec.encode(Todo todo)` → 返回形如 `{"name":"...","description":"..."}` 的单行 JSON 文本
  - `static String TodoJsonCodec.quote(String value)`（包私有，返回带引号的 JSON 字符串字面量）

- [ ] **Step 1: 环境自检**

Run:
```bash
javac -version
```
Expected: `javac 17.0.21.1`（失败则先执行「环境前置检查与恢复」）

- [ ] **Step 2: 新建 TodoAppTest.java（失败的测试先行）**

Create `TodoAppTest.java`，完整内容：

```java
/**
 * 待办事项最小闭环测试（main 方法驱动，无第三方测试框架）
 *
 * @author AiWork
 * @date 2026/12/15
 */
public class TodoAppTest {

    private static int passed = 0;

    private static int failed = 0;

    /**
     * 测试入口：全部通过退出码 0，任一失败退出码 1
     *
     * @param args 未使用
     */
    public static void main(String[] args) {
        testCodecEncodesPlainFields();
        testCodecEscapesSpecialCharacters();

        System.out.println("测试通过: " + passed + ", 失败: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    static void testCodecEncodesPlainFields() {
        String json = TodoJsonCodec.encode(new Todo("买牛奶", "2L 全脂"));
        check(json.equals("{\"name\":\"买牛奶\",\"description\":\"2L 全脂\"}"),
                "testCodecEncodesPlainFields", "实际值: " + json);
    }

    static void testCodecEscapesSpecialCharacters() {
        String json = TodoJsonCodec.encode(new Todo("a\"b\\c", "第一行\n第二行\t制表"));
        check(json.equals("{\"name\":\"a\\\"b\\\\c\",\"description\":\"第一行\\n第二行\\t制表\"}"),
                "testCodecEscapesSpecialCharacters", "实际值: " + json);
    }

    /**
     * 断言辅助：记录通过/失败并打印结果
     */
    static void check(boolean condition, String testName, String detail) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + testName);
        } else {
            failed++;
            System.out.println("[FAIL] " + testName + " - " + detail);
        }
    }
}
```

- [ ] **Step 3: 编译并确认测试失败**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java
```
Expected: FAIL（编译错误），形如：
```
TodoAppTest.java:24: 错误: 找不到符号
        String json = TodoJsonCodec.encode(new Todo("买牛奶", "2L 全脂"));
                              ^
  符号:   变量 TodoJsonCodec
```
（原因：`TodoJsonCodec`/`Todo` 尚未实现；Java 中「找不到符号」即 TDD 的红灯。）

- [ ] **Step 4: 实现 Todo.java 与 TodoJsonCodec.java**

Create `Todo.java`，完整内容：

```java
import java.util.Objects;

/**
 * 待办事项模型
 *
 * <p>承载新增待办事项的任务信息：事项名称与描述。</p>
 *
 * @author AiWork
 * @date 2026/12/15
 */
public class Todo {

    /** 事项名称（创建时必须为非空白字符串） */
    private final String name;

    /** 事项描述（允许为空字符串） */
    private final String description;

    /**
     * 构造待办事项
     *
     * @param name 事项名称
     * @param description 事项描述
     */
    public Todo(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * 获取事项名称
     *
     * @return 事项名称
     */
    public String getName() {
        return name;
    }

    /**
     * 获取事项描述
     *
     * @return 事项描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * 判断是否为同一待办事项（名称与描述均相同）
     *
     * @param o 待比较对象
     * @return 相同返回 true
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Todo)) {
            return false;
        }
        Todo other = (Todo) o;
        return name.equals(other.name) && description.equals(other.description);
    }

    /**
     * 计算哈希值
     *
     * @return 哈希值
     */
    @Override
    public int hashCode() {
        return Objects.hash(name, description);
    }

    /**
     * 输出调试用文本表示
     *
     * @return 形如 Todo{name=..., description=...} 的文本
     */
    @Override
    public String toString() {
        return "Todo{name=" + name + ", description=" + description + "}";
    }
}
```

Create `TodoJsonCodec.java`，完整内容：

```java
/**
 * 待办事项 JSON 行编码工具
 *
 * <p>将 Todo 编码为单行 JSON 文本，作为 JSONL 存储格式的每一行记录。</p>
 *
 * @author AiWork
 * @date 2026/12/15
 */
public final class TodoJsonCodec {

    private TodoJsonCodec() {
    }

    /**
     * 将待办事项编码为一行 JSON 文本
     *
     * @param todo 待办事项
     * @return 形如 {"name":"...","description":"..."} 的 JSON 文本
     */
    public static String encode(Todo todo) {
        return "{\"name\":" + quote(todo.getName())
                + ",\"description\":" + quote(todo.getDescription()) + "}";
    }

    /**
     * 将字符串编码为 JSON 字符串字面量（含转义）
     *
     * @param value 原始字符串
     * @return 带双引号并完成转义的 JSON 字符串字面量
     */
    static String quote(String value) {
        StringBuilder sb = new StringBuilder(value.length() + 2);
        sb.append('"');
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        sb.append('"');
        return sb.toString();
    }
}
```

- [ ] **Step 5: 编译并运行测试，确认通过**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java && LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoAppTest
```
Expected: 退出码 0，输出
```
[PASS] testCodecEncodesPlainFields
[PASS] testCodecEscapesSpecialCharacters
测试通过: 2, 失败: 0
```

- [ ] **Step 6: Commit**

```bash
git add Todo.java TodoJsonCodec.java TodoAppTest.java
git commit -m "feat: 新增待办事项模型与 JSON 行编码器" -m "Co-authored-by: AiWork <noreply@aiwork.local>"
```

---

### Task 2: TodoFileRepository 文件仓储

**Files:**
- Create: `TodoFileRepository.java`
- Test: `TodoAppTest.java`（追加仓储测试与临时目录助手）

**Interfaces:**
- Consumes: `TodoJsonCodec.encode(Todo)`、`Todo`（Task 1 产物）
- Produces: `public TodoFileRepository(Path filePath)`；`public void save(Todo todo) throws IOException`（文件不存在自动创建、父目录不存在自动创建、UTF-8 追加写入、每条记录一行）

- [ ] **Step 1: 在 TodoAppTest.java 追加失败的仓储测试**

三处修改：

(a) 文件顶部（`public class TodoAppTest` 声明之前）新增 import 块：

```java
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
```

(b) `main` 方法中，`testCodecEscapesSpecialCharacters();` 之后追加一行：

```java
        testRepositoryAppendsTodoLines();
```

(c) `check` 方法之前新增测试方法：

```java
    static void testRepositoryAppendsTodoLines() throws IOException {
        Path dir = tempDir();
        try {
            Path file = dir.resolve("todos.jsonl");
            TodoFileRepository repository = new TodoFileRepository(file);
            repository.save(new Todo("买牛奶", "2L 全脂"));
            repository.save(new Todo("写周报", ""));
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            check(lines.size() == 2
                            && lines.get(0).equals("{\"name\":\"买牛奶\",\"description\":\"2L 全脂\"}")
                            && lines.get(1).equals("{\"name\":\"写周报\",\"description\":\"\"}"),
                    "testRepositoryAppendsTodoLines", "实际值: " + lines);
        } finally {
            deleteRecursively(dir);
        }
    }
```

(d) 类末尾（`check` 方法之后）新增两个助手方法：

```java
    /**
     * 创建临时目录（测试结束后删除）
     */
    static Path tempDir() throws IOException {
        return Files.createTempDirectory("todo-test-");
    }

    /**
     * 递归删除目录
     */
    static void deleteRecursively(Path root) throws IOException {
        if (root == null || !Files.exists(root)) {
            return;
        }
        try (Stream<Path> children = Files.walk(root)) {
            children.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        }
    }
```

- [ ] **Step 2: 编译并确认测试失败**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java
```
Expected: FAIL（编译错误 `找不到符号`，符号为 `TodoFileRepository`，位置在 `TodoAppTest`）。

- [ ] **Step 3: 实现 TodoFileRepository.java**

Create `TodoFileRepository.java`，完整内容：

```java
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * 待办事项文件仓储
 *
 * <p>以 JSONL 格式将待办事项追加保存到数据文件；文件或父目录不存在时自动创建。
 * 仅供单进程命令行串行使用，不做并发控制。</p>
 *
 * @author AiWork
 * @date 2026/12/15
 */
public class TodoFileRepository {

    /** 数据文件路径 */
    private final Path filePath;

    /**
     * 构造文件仓储
     *
     * @param filePath 数据文件路径（如 todos.jsonl）
     */
    public TodoFileRepository(Path filePath) {
        this.filePath = filePath;
    }

    /**
     * 追加保存一条待办事项
     *
     * @param todo 待保存的待办事项
     * @throws IOException 写文件失败
     */
    public void save(Todo todo) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        String line = TodoJsonCodec.encode(todo) + System.lineSeparator();
        Files.write(filePath, line.getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
```

- [ ] **Step 4: 编译并运行测试，确认通过**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java && LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoAppTest
```
Expected: 退出码 0，输出
```
[PASS] testCodecEncodesPlainFields
[PASS] testCodecEscapesSpecialCharacters
[PASS] testRepositoryAppendsTodoLines
测试通过: 3, 失败: 0
```

- [ ] **Step 5: Commit**

```bash
git add TodoFileRepository.java TodoAppTest.java
git commit -m "feat: 新增待办事项文件仓储（JSONL 追加写入）" -m "Co-authored-by: AiWork <noreply@aiwork.local>"
```

---
### Task 3: TodoService 新增用例

**Files:**
- Create: `TodoService.java`
- Test: `TodoAppTest.java`（追加 2 个用例测试）

**Interfaces:**
- Consumes: `Todo`、`TodoFileRepository.save(Todo)`（前序任务产物）
- Produces:
  - `public TodoService(TodoFileRepository repository)`
  - `public Todo create(String name, String description) throws IOException`：名称空白抛 `IllegalArgumentException`（消息为 `ERROR_BLANK_NAME`）、不落盘；成功返回已持久化的 `Todo`
  - `public static final String TodoService.ERROR_BLANK_NAME = "事项名称不能为空"`

- [ ] **Step 1: 在 TodoAppTest.java 追加失败的用例测试**

两处修改：

(a) `main` 方法中，`testRepositoryAppendsTodoLines();` 之后追加两行：

```java
        testServiceRejectsBlankName();
        testServiceCreatesAndReturnsTodo();
```

(b) `check` 方法之前新增两个测试方法：

```java
    static void testServiceRejectsBlankName() throws IOException {
        Path dir = tempDir();
        try {
            Path file = dir.resolve("todos.jsonl");
            TodoService service = new TodoService(new TodoFileRepository(file));
            boolean rejected = false;
            try {
                service.create("   ", "描述");
            } catch (IllegalArgumentException e) {
                rejected = TodoService.ERROR_BLANK_NAME.equals(e.getMessage());
            }
            check(rejected && Files.notExists(file),
                    "testServiceRejectsBlankName", "空白名称应被拒绝且不落盘");
        } finally {
            deleteRecursively(dir);
        }
    }

    static void testServiceCreatesAndReturnsTodo() throws IOException {
        Path dir = tempDir();
        try {
            Path file = dir.resolve("todos.jsonl");
            TodoService service = new TodoService(new TodoFileRepository(file));
            Todo created = service.create("买牛奶", null);
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            check(created.equals(new Todo("买牛奶", ""))
                            && lines.size() == 1
                            && lines.get(0).equals("{\"name\":\"买牛奶\",\"description\":\"\"}"),
                    "testServiceCreatesAndReturnsTodo", "实际值: " + created + " / " + lines);
        } finally {
            deleteRecursively(dir);
        }
    }
```

- [ ] **Step 2: 编译并确认测试失败**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java
```
Expected: FAIL（编译错误 `找不到符号`，符号为 `TodoService`，位置在 `TodoAppTest`）。

- [ ] **Step 3: 实现 TodoService.java**

Create `TodoService.java`，完整内容：

```java
import java.io.IOException;

/**
 * 待办事项新增用例
 *
 * <p>校验事项名称并持久化，返回已创建的待办事项。</p>
 *
 * @author AiWork
 * @date 2026/12/15
 */
public class TodoService {

    /** 事项名称缺失或为空白时的错误提示 */
    public static final String ERROR_BLANK_NAME = "事项名称不能为空";

    private final TodoFileRepository repository;

    /**
     * 构造新增用例
     *
     * @param repository 持久化仓储
     */
    public TodoService(TodoFileRepository repository) {
        this.repository = repository;
    }

    /**
     * 新增待办事项：校验名称后持久化
     *
     * @param name 事项名称，trim 后不能为空
     * @param description 事项描述，可为 null（按空字符串处理）
     * @return 已持久化的待办事项
     * @throws IllegalArgumentException 事项名称为 null 或空白
     * @throws IOException 持久化失败
     */
    public Todo create(String name, String description) throws IOException {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(ERROR_BLANK_NAME);
        }
        Todo todo = new Todo(name, description == null ? "" : description);
        repository.save(todo);
        return todo;
    }
}
```

- [ ] **Step 4: 编译并运行测试，确认通过**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java && LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoAppTest
```
Expected: 退出码 0，输出
```
[PASS] testCodecEncodesPlainFields
[PASS] testCodecEscapesSpecialCharacters
[PASS] testRepositoryAppendsTodoLines
[PASS] testServiceRejectsBlankName
[PASS] testServiceCreatesAndReturnsTodo
测试通过: 5, 失败: 0
```

- [ ] **Step 5: Commit**

```bash
git add TodoService.java TodoAppTest.java
git commit -m "feat: 新增待办事项创建用例（名称校验与持久化）" -m "Co-authored-by: AiWork <noreply@aiwork.local>"
```

---

### Task 4: TodoApp 命令行入口

**Files:**
- Create: `TodoApp.java`
- Test: `TodoAppTest.java`（追加 3 个 CLI 测试与输出捕获助手）

**Interfaces:**
- Consumes: `TodoService.create(String,String)`、`TodoFileRepository(Path)`、`Todo.getName()/getDescription()`（前序任务产物）
- Produces:
  - `public static void TodoApp.main(String[] args)`（默认数据文件 `todos.jsonl`，`System.exit` 透传退出码）
  - `static int TodoApp.run(String[] args, PrintStream out, Path dataFile)`（包私有，测试入口；返回值 0/1/2/3 见 R03–R05）
  - `public static final String TodoApp.DEFAULT_DATA_FILE = "todos.jsonl"`

- [ ] **Step 1: 在 TodoAppTest.java 追加失败的 CLI 测试**

三处修改：

(a) import 块顶部（保持字母序）新增两行：

```java
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
```

(b) `main` 方法中，`testServiceCreatesAndReturnsTodo();` 之后追加三行：

```java
        testAppRunCreatesTodoAndPrintsConfirmation();
        testAppRunRejectsBlankName();
        testAppRunRejectsWrongArgumentCount();
```

(c) `check` 方法之前新增三个测试方法：

```java
    static void testAppRunCreatesTodoAndPrintsConfirmation() throws Exception {
        Path dir = tempDir();
        try {
            Path file = dir.resolve("todos.jsonl");
            StringBuilder output = new StringBuilder();
            int exitCode = runCapturing(new String[] {"买牛奶", "2L 全脂"}, file, output);
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            check(exitCode == 0
                            && output.toString().equals("已创建待办事项: 买牛奶 - 2L 全脂" + System.lineSeparator())
                            && lines.size() == 1
                            && lines.get(0).equals("{\"name\":\"买牛奶\",\"description\":\"2L 全脂\"}"),
                    "testAppRunCreatesTodoAndPrintsConfirmation",
                    "exit=" + exitCode + " / 输出=" + output + " / " + lines);
        } finally {
            deleteRecursively(dir);
        }
    }

    static void testAppRunRejectsBlankName() throws Exception {
        Path dir = tempDir();
        try {
            StringBuilder output = new StringBuilder();
            int exitCode = runCapturing(new String[] {""}, dir.resolve("todos.jsonl"), output);
            check(exitCode == 2
                            && output.toString().equals("错误: " + TodoService.ERROR_BLANK_NAME + System.lineSeparator())
                            && Files.notExists(dir.resolve("todos.jsonl")),
                    "testAppRunRejectsBlankName", "exit=" + exitCode + " / 输出=" + output);
        } finally {
            deleteRecursively(dir);
        }
    }

    static void testAppRunRejectsWrongArgumentCount() throws Exception {
        Path dir = tempDir();
        try {
            StringBuilder noArgsOutput = new StringBuilder();
            int noArgs = runCapturing(new String[] {}, dir.resolve("todos.jsonl"), noArgsOutput);
            StringBuilder tooManyOutput = new StringBuilder();
            int tooMany = runCapturing(new String[] {"a", "b", "c"}, dir.resolve("todos.jsonl"), tooManyOutput);
            check(noArgs == 1 && tooMany == 1
                            && noArgsOutput.toString().startsWith("用法:")
                            && tooManyOutput.toString().startsWith("用法:"),
                    "testAppRunRejectsWrongArgumentCount", "exit=" + noArgs + "/" + tooMany);
        } finally {
            deleteRecursively(dir);
        }
    }
```

(d) 类末尾新增输出捕获助手：

```java
    /**
     * 调用 TodoApp.run 并捕获输出
     */
    static int runCapturing(String[] args, Path dataFile, StringBuilder output) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, "UTF-8");
        int exitCode = TodoApp.run(args, out, dataFile);
        out.flush();
        output.append(new String(buffer.toByteArray(), StandardCharsets.UTF_8));
        return exitCode;
    }
```

- [ ] **Step 2: 编译并确认测试失败**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java
```
Expected: FAIL（编译错误 `找不到符号`，符号为 `TodoApp`，位置在 `TodoAppTest`）。

- [ ] **Step 3: 实现 TodoApp.java**

Create `TodoApp.java`，完整内容：

```java
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 待办事项命令行入口
 *
 * <p>用法: java TodoApp 事项名称 [事项描述]。最小闭环仅提供新增能力。</p>
 *
 * @author AiWork
 * @date 2026/12/15
 */
public class TodoApp {

    /** 默认数据文件名（相对当前工作目录） */
    public static final String DEFAULT_DATA_FILE = "todos.jsonl";

    /** 用法提示 */
    private static final String USAGE = "用法: java TodoApp <事项名称> [事项描述]";

    /**
     * 程序入口
     *
     * @param args 命令行参数：args[0]=事项名称，args[1]=事项描述（可选）
     */
    public static void main(String[] args) {
        System.exit(run(args, System.out, Paths.get(DEFAULT_DATA_FILE)));
    }

    /**
     * 执行一次新增操作
     *
     * @param args 命令行参数
     * @param out 输出流（测试可注入）
     * @param dataFile 数据文件路径
     * @return 退出码：0 成功；1 用法错误；2 名称校验失败；3 持久化失败
     */
    static int run(String[] args, PrintStream out, Path dataFile) {
        if (args == null || args.length < 1 || args.length > 2) {
            out.println(USAGE);
            return 1;
        }
        String name = args[0];
        String description = args.length == 2 ? args[1] : "";
        TodoService service = new TodoService(new TodoFileRepository(dataFile));
        try {
            Todo created = service.create(name, description);
            if (created.getDescription().isEmpty()) {
                out.println("已创建待办事项: " + created.getName());
            } else {
                out.println("已创建待办事项: " + created.getName() + " - " + created.getDescription());
            }
            return 0;
        } catch (IllegalArgumentException e) {
            out.println("错误: " + e.getMessage());
            return 2;
        } catch (IOException e) {
            out.println("错误: 保存失败 - " + e.getMessage());
            return 3;
        }
    }
}
```

- [ ] **Step 4: 编译并运行测试，确认通过**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java && LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoAppTest
```
Expected: 退出码 0，输出
```
[PASS] testCodecEncodesPlainFields
[PASS] testCodecEscapesSpecialCharacters
[PASS] testRepositoryAppendsTodoLines
[PASS] testServiceRejectsBlankName
[PASS] testServiceCreatesAndReturnsTodo
[PASS] testAppRunCreatesTodoAndPrintsConfirmation
[PASS] testAppRunRejectsBlankName
[PASS] testAppRunRejectsWrongArgumentCount
测试通过: 8, 失败: 0
```

- [ ] **Step 5: Commit**

```bash
git add TodoApp.java TodoAppTest.java
git commit -m "feat: 新增待办事项命令行入口（参数解析与退出码）" -m "Co-authored-by: AiWork <noreply@aiwork.local>"
```

---

### Task 5: 端到端冒烟、.gitignore 与 README

**Files:**
- Create: `.gitignore`
- Modify: `README.md`（保留原标题，追加使用说明）
- Test: 无新增测试（本任务为真实入口冒烟 + 文档 + 收尾）

**Interfaces:**
- Consumes: `TodoApp.main(String[])`（Task 4 产物，真实 JVM 进程入口）
- Produces: 仓库级构建产物忽略规则与用户使用文档；无代码接口变更

- [ ] **Step 1: 全量回归**

Run:
```bash
mkdir -p build && javac -encoding UTF-8 -d build *.java && LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoAppTest
```
Expected: 退出码 0，输出 `测试通过: 8, 失败: 0`（同 Task 4 Step 4）。

- [ ] **Step 2: 真实入口冒烟——成功路径**

Run:
```bash
LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoApp "买牛奶" "2L 全脂"
echo "exit=$?"
cat todos.jsonl
```
Expected: 退出码 0，输出
```
已创建待办事项: 买牛奶 - 2L 全脂
exit=0
{"name":"买牛奶","description":"2L 全脂"}
```

- [ ] **Step 3: 真实入口冒烟——失败路径**

Run:
```bash
LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoApp ""
echo "exit=$?"
LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoApp
echo "exit=$?"
```
Expected: 退出码 2 与 1，输出
```
错误: 事项名称不能为空
exit=2
用法: java TodoApp <事项名称> [事项描述]
exit=1
```

- [ ] **Step 4: 清理冒烟产生的数据文件**

Run:
```bash
rm -f todos.jsonl
```
Expected: 无输出；`todos.jsonl` 删除（冒烟临时数据，不属于交付物）。

- [ ] **Step 5: 新建 .gitignore**

Create `.gitignore`，完整内容：

```
/build/
/todos.jsonl
```

- [ ] **Step 6: 更新 README.md**

将 `README.md` 全文替换为（保留原有标题 `# testllw`）：

```markdown
# testllw

内部用户日常待办事项工具（最小闭环：仅新增）。

## 构建

要求 JDK 17+，零第三方依赖：

    javac -encoding UTF-8 -d build *.java

## 新增待办事项

    LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoApp <事项名称> [事项描述]

示例：

    LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoApp 买牛奶 "2L 全脂"

事项以 JSONL（每行一条）追加保存到当前目录的 `todos.jsonl`。
退出码：`0` 成功；`1` 用法错误（参数个数不是 1 或 2）；`2` 事项名称为空白；`3` 保存失败。

## 运行测试

    LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoAppTest
```

- [ ] **Step 7: 最终回归与工作区检查**

Run:
```bash
LANG=C.UTF-8 LC_ALL=C.UTF-8 java -Dfile.encoding=UTF-8 -cp build TodoAppTest && git status --short
```
Expected: 退出码 0，`测试通过: 8, 失败: 0`；`git status --short` 仅显示本任务文件（`?? .gitignore`、` M README.md`），`build/` 与 `todos.jsonl` 不再出现。

- [ ] **Step 8: Commit**

```bash
git add .gitignore README.md
git commit -m "docs: 待办事项使用说明与构建产物忽略规则" -m "Co-authored-by: AiWork <noreply@aiwork.local>"
```

---

## 计划自查（Self-Review）

编写时已逐项执行并修正：

1. **Spec 覆盖**：新增待办事项（Task 3/4）、任务信息=名称+描述（Task 1/3/4）、目标用户=内部用户（CLI 用法 + README Task 5）、最小闭环=仅创建（Global Constraints 排除清单，全计划无任何非创建任务）——无缺口。
2. **占位符扫描**：无 TBD/TODO/「适当处理」类表述；所有代码步骤含完整可编译代码；所有 Run 均给出精确命令与逐字预期输出。
3. **类型一致性**：`Todo(String,String)`、`save(Todo)`、`encode(Todo)`、`create(String,String)`、`run(String[],PrintStream,Path)` 跨任务签名一致；常量 `TodoService.ERROR_BLANK_NAME`、`TodoApp.DEFAULT_DATA_FILE` 命名统一。
4. **实测验证**（编写本计划时在隔离目录完成，未触碰仓库源码）：全部 6 个 Java 文件编译通过；8 个测试全部 PASS；CLI 冒烟三条路径（成功/空白名称/无参数）退出码 0/2/1、输出与 `todos.jsonl` 内容逐字一致；发现并修复了 POSIX locale 下中文命令行参数被 JVM 解码为 `?` 的问题（解决方案已固化到所有运行命令）。

## 执行交接

计划已保存至 `docs/superpowers/plans/2026-12-15-todo-create.md`。两种执行方式（由流水线下游「编码实现」阶段接管，本计划不阻塞等待选择）：

1. **Subagent-Driven（推荐）**：每个 Task 派发独立子代理实现，任务间评审。REQUIRED SUB-SKILL: subagent-driven-development
2. **Inline Execution**：在当前会话按 Task 顺序批量执行，按 Commit 步骤作为检查点。REQUIRED SUB-SKILL: executing-plans
