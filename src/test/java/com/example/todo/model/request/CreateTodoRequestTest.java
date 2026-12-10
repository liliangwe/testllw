package com.example.todo.model.request;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * {@link CreateTodoRequest} 日志脱敏测试
 *
 * @author AiWork
 * @date 2026/12/10
 */
class CreateTodoRequestTest {

    /** 事项描述中的用户自由文本 */
    private static final String SENSITIVE_DESCRIPTION = "含用户隐私的自由文本";

    /**
     * 安全约束：toString 禁止输出事项描述全文（系分 5.1、6.4.3）
     */
    @Test
    void should_maskDescription_when_toStringIsCalled() {
        // Arrange
        CreateTodoRequest request = new CreateTodoRequest();
        request.setName("完成系分设计文档");
        request.setDescription(SENSITIVE_DESCRIPTION);

        // Act
        String text = request.toString();

        // Assert
        assertThat(text).doesNotContain(SENSITIVE_DESCRIPTION);
        assertThat(text).contains("description='***'");
    }
}
