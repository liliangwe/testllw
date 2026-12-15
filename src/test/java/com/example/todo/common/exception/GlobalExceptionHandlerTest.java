package com.example.todo.common.exception;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.common.constant.TodoErrorCode;
import com.example.todo.controller.TodoController;
import com.example.todo.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * {@link GlobalExceptionHandler} 请求体解析异常处理测试
 *
 * @author AiWork
 * @date 2026/12/15
 */
class GlobalExceptionHandlerTest {

    /** 测试租户 ID */
    private static final String TENANT_ID = "tenant_0001";

    /** 租户 ID 请求头 */
    private static final String TENANT_ID_HEADER = "X-Tenant-Id";

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TodoController(mock(TodoService.class)))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ==================== handleHttpMessageNotReadableException 测试 ====================

    /**
     * 异常路径：请求体为非法 JSON 时返回 TODO_001 且 HTTP 200
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnParamInvalid_when_requestBodyIsInvalidJson() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(TENANT_ID_HEADER, TENANT_ID)
                        .content("{\"name\":"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.PARAM_NAME_INVALID))
                .andExpect(jsonPath("$.msg").value(TodoErrorCode.MSG_PARAM_INVALID));
    }

    /**
     * 异常路径：请求体缺失时返回 TODO_001 且 HTTP 200
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnParamInvalid_when_requestBodyIsMissing() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/todo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(TENANT_ID_HEADER, TENANT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.PARAM_NAME_INVALID))
                .andExpect(jsonPath("$.msg").value(TodoErrorCode.MSG_PARAM_INVALID));
    }
}
