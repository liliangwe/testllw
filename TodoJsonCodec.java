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
