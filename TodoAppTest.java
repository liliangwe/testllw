import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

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
    public static void main(String[] args) throws Exception {
        testCodecEncodesPlainFields();
        testCodecEscapesSpecialCharacters();
        testRepositoryAppendsTodoLines();
        testServiceRejectsBlankName();
        testServiceCreatesAndReturnsTodo();
        testAppRunCreatesTodoAndPrintsConfirmation();
        testAppRunRejectsBlankName();
        testAppRunRejectsWrongArgumentCount();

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
}
