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
