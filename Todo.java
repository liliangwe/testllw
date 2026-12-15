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
