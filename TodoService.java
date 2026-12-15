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
