package com.example.todo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.common.constant.TenantConstants;
import com.example.todo.common.constant.TodoErrorCode;
import com.example.todo.common.exception.BusinessException;
import com.example.todo.model.dto.TodoItemDTO;
import com.example.todo.model.request.CreateTodoRequest;
import com.example.todo.service.TodoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * {@link TodoController} 接口层切片测试，覆盖参数校验边界与错误码映射
 *
 * @author AiWork
 * @date 2026/12/10
 */
@WebMvcTest(controllers = TodoController.class)
class TodoControllerTest {

    /** 新增待办事项接口路径 */
    private static final String API_PATH = "/api/todo";

    /** 测试租户 ID */
    private static final String TENANT_ID = "tenant_0001";

    /** 测试事项名称 */
    private static final String NAME = "完成系分设计文档";

    /** 测试事项描述 */
    private static final String DESCRIPTION = "完成待办事项模块的系分设计并输出 design.md";

    /** 接口返回的待办事项 ID */
    private static final Long GENERATED_ID = 1001L;

    /** 接口返回的创建时间 */
    private static final String GMT_CREATE = "2026-12-10 08:47:00";

    /** 事项名称最大长度 */
    private static final int MAX_NAME_LENGTH = 200;

    /** 事项描述最大长度 */
    private static final int MAX_DESCRIPTION_LENGTH = 2000;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TodoService todoService;

    /**
     * 正常路径：合法请求返回成功出参，且租户 ID 由请求头透传（W01、R06）
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnSuccessResponse_when_requestIsValid() throws Exception {
        // Arrange
        when(todoService.createTodo(any(CreateTodoRequest.class), eq(TENANT_ID))).thenReturn(buildTodoItemDTO());

        // Act & Assert
        mockMvc.perform(post(TodoControllerTest.API_PATH)
                        .header(TenantConstants.TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME, DESCRIPTION)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.SUCCESS))
                .andExpect(jsonPath("$.data.id").value(GENERATED_ID))
                .andExpect(jsonPath("$.data.name").value(NAME))
                .andExpect(jsonPath("$.data.gmtCreate").value(GMT_CREATE));
    }

    /**
     * 参数校验：事项名称为空白时映射 TODO_001，且不进入业务方法（R01）
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnTodo001_when_nameIsBlank() throws Exception {
        // Act & Assert
        mockMvc.perform(post(TodoControllerTest.API_PATH)
                        .header(TenantConstants.TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody("   ", DESCRIPTION)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.PARAM_NAME_INVALID));
        verify(todoService, never()).createTodo(any(CreateTodoRequest.class), any());
    }

    /**
     * 参数校验：事项名称超过 200 字符时映射 TODO_001（R02）
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnTodo001_when_nameExceedsMaxLength() throws Exception {
        // Arrange
        String tooLongName = "a".repeat(MAX_NAME_LENGTH + 1);

        // Act & Assert
        mockMvc.perform(post(TodoControllerTest.API_PATH)
                        .header(TenantConstants.TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(tooLongName, DESCRIPTION)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.PARAM_NAME_INVALID));
    }

    /**
     * 参数校验：事项描述超过 2000 字符时映射 TODO_002（R03）
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnTodo002_when_descriptionExceedsMaxLength() throws Exception {
        // Arrange
        String tooLongDescription = "a".repeat(MAX_DESCRIPTION_LENGTH + 1);

        // Act & Assert
        mockMvc.perform(post(TodoControllerTest.API_PATH)
                        .header(TenantConstants.TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME, tooLongDescription)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.PARAM_DESCRIPTION_INVALID));
    }

    /**
     * 租户缺失：业务校验抛出 TODO_003，由全局异常处理器转换为 HTTP 200 错误出参（R04）
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnTodo003_when_tenantIdIsMissing() throws Exception {
        // Arrange
        when(todoService.createTodo(any(CreateTodoRequest.class), isNull()))
                .thenThrow(new BusinessException(TodoErrorCode.TENANT_INFO_MISSING,
                        TodoErrorCode.MSG_TENANT_INFO_MISSING));

        // Act & Assert
        mockMvc.perform(post(TodoControllerTest.API_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME, DESCRIPTION)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.TENANT_INFO_MISSING))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    /**
     * 系统异常：业务处理失败映射 TODO_500 且返回 HTTP 500（R05）
     *
     * @throws Exception 请求执行异常
     */
    @Test
    void should_returnTodo500_when_systemErrorOccurs() throws Exception {
        // Arrange
        when(todoService.createTodo(any(CreateTodoRequest.class), eq(TENANT_ID)))
                .thenThrow(new BusinessException(TodoErrorCode.SYSTEM_ERROR, TodoErrorCode.MSG_SYSTEM_ERROR));

        // Act & Assert
        mockMvc.perform(post(TodoControllerTest.API_PATH)
                        .header(TenantConstants.TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME, DESCRIPTION)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(TodoErrorCode.SYSTEM_ERROR));
    }

    /**
     * 构造请求体 JSON
     *
     * @param name        事项名称
     * @param description 事项描述
     * @return 请求体 JSON 字符串
     * @throws Exception 序列化异常
     */
    private String buildRequestBody(String name, String description) throws Exception {
        CreateTodoRequest request = new CreateTodoRequest();
        request.setName(name);
        request.setDescription(description);
        return objectMapper.writeValueAsString(request);
    }

    /**
     * 构造接口出参
     *
     * @return 待办事项数据传输对象
     */
    private TodoItemDTO buildTodoItemDTO() {
        TodoItemDTO todoItemDTO = new TodoItemDTO();
        todoItemDTO.setId(GENERATED_ID);
        todoItemDTO.setName(NAME);
        todoItemDTO.setDescription(DESCRIPTION);
        todoItemDTO.setGmtCreate(GMT_CREATE);
        return todoItemDTO;
    }
}
