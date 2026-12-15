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
