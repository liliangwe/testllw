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
