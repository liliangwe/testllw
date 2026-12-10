package com.example.todo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.todo.common.constant.TodoErrorCode;
import com.example.todo.common.exception.BusinessException;
import com.example.todo.dao.mapper.TodoItemMapper;
import com.example.todo.model.dto.TodoItemDTO;
import com.example.todo.model.request.CreateTodoRequest;
import com.example.todo.service.TodoService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * {@link TodoController} 切片测试，覆盖新增待办事项接口的入参校验与租户透传
 *
 * @author AiWork
 * @date 2026/12/10
 */
@WebMvcTest(TodoController.class)
class TodoControllerTest {

    /** 新增待办事项接口路径 */
    private static final String CREATE_TODO_URL = "/api/todo";

    /** 租户 ID 请求头 */
    private static final String TENANT_ID_HEADER = "X-Tenant-Id";

    /** 测试租户 ID */
    private static final String TENANT_ID = "tenant_0001";

    /** 测试事项名称 */
    private static final String NAME = "完成系分设计文档";

    /** 测试事项描述 */
    private static final String DESCRIPTION = "完成待办事项模块的系分设计并输出 design.md";

    /** 接口返回的创建时间（由 Service 组装，Controller 仅透传） */
    private static final String GMT_CREATE = "2026-12-10 10:00:00";

    /** 数据库回填的自增主键 */
    private static final Long GENERATED_ID = 1001L;

    /** 事项名称最大长度 */
    private static final int MAX_NAME_LENGTH = 200;

    /** 事项描述最大长度 */
    private static final int MAX_DESCRIPTION_LENGTH = 2000;

    /** 超出事项名称最大长度一个字符的名称 */
    private static final String NAME_TOO_LONG = "a".repeat(MAX_NAME_LENGTH + 1);

    /** 超出事项描述最大长度一个字符的描述 */
    private static final String DESCRIPTION_TOO_LONG = "a".repeat(MAX_DESCRIPTION_LENGTH + 1);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TodoService todoService;

    /**
     * 持久层 Mapper：启动类上的 @MapperScan 会在切片上下文中注册该 Bean，但切片不加载数据源，
     * 因此以 Mock 代替，保证 Web 层切片上下文可独立启动
     */
    @MockBean
    private TodoItemMapper todoItemMapper;

    // ==================== 正常路径 ====================

    /**
     * 正常路径：合法请求 + 合法租户请求头，返回 SUCCESS 与完整的待办事项信息，且租户 ID 透传给 Service
     */
    @Test
    void should_returnTodoItem_when_requestIsValid() throws Exception {
        // Arrange
        when(todoService.createTodo(any(CreateTodoRequest.class), eq(TENANT_ID)))
                .thenReturn(buildTodoItemDTO());

        // Act
        MvcResult mvcResult = mockMvc.perform(post(CREATE_TODO_URL)
                        .header(TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME, DESCRIPTION)))
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        JsonNode body = readResponseBody(mvcResult);
        assertThat(body.path("code").asText()).isEqualTo(TodoErrorCode.SUCCESS);
        assertThat(body.path("msg").asText()).isEqualTo(TodoErrorCode.SUCCESS);
        assertThat(body.path("data").path("id").asLong()).isEqualTo(GENERATED_ID);
        assertThat(body.path("data").path("name").asText()).isEqualTo(NAME);
        assertThat(body.path("data").path("description").asText()).isEqualTo(DESCRIPTION);
        assertThat(body.path("data").path("gmtCreate").asText()).isEqualTo(GMT_CREATE);

        ArgumentCaptor<CreateTodoRequest> captor = ArgumentCaptor.forClass(CreateTodoRequest.class);
        verify(todoService).createTodo(captor.capture(), eq(TENANT_ID));
        assertThat(captor.getValue().getName()).isEqualTo(NAME);
        assertThat(captor.getValue().getDescription()).isEqualTo(DESCRIPTION);
    }

    // ==================== 参数校验异常路径 ====================

    /**
     * 参数校验：事项名称为空时返回 TODO_001，且不进入 Service
     */
    @Test
    void should_returnTodo001_when_nameIsBlank() throws Exception {
        // Act
        MvcResult mvcResult = mockMvc.perform(post(CREATE_TODO_URL)
                        .header(TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody("", DESCRIPTION)))
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        JsonNode body = readResponseBody(mvcResult);
        assertThat(body.path("code").asText()).isEqualTo(TodoErrorCode.PARAM_NAME_INVALID);
        assertThat(body.path("msg").asText()).isEqualTo("事项名称不能为空");
        verify(todoService, never()).createTodo(any(CreateTodoRequest.class), any());
    }

    /**
     * 参数校验：事项名称超过 200 字符时返回 TODO_001
     */
    @Test
    void should_returnTodo001_when_nameIsTooLong() throws Exception {
        // Act
        MvcResult mvcResult = mockMvc.perform(post(CREATE_TODO_URL)
                        .header(TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME_TOO_LONG, DESCRIPTION)))
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        JsonNode body = readResponseBody(mvcResult);
        assertThat(body.path("code").asText()).isEqualTo(TodoErrorCode.PARAM_NAME_INVALID);
        assertThat(body.path("msg").asText()).isEqualTo("事项名称长度不能超过200字符");
        verify(todoService, never()).createTodo(any(CreateTodoRequest.class), any());
    }

    /**
     * 参数校验：事项描述超过 2000 字符时返回 TODO_002
     *
     * <p>提示文案以生产校验注解 CreateTodoRequest 为准，本用例断言其实际取值，避免测试侧重复定义文案。
     */
    @Test
    void should_returnTodo002_when_descriptionIsTooLong() throws Exception {
        // Act
        MvcResult mvcResult = mockMvc.perform(post(CREATE_TODO_URL)
                        .header(TENANT_ID_HEADER, TENANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME, DESCRIPTION_TOO_LONG)))
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        JsonNode body = readResponseBody(mvcResult);
        assertThat(body.path("code").asText()).isEqualTo(TodoErrorCode.PARAM_DESCRIPTION_INVALID);
        assertThat(body.path("msg").asText()).isEqualTo("事项描述长度不能超过2000字符");
        verify(todoService, never()).createTodo(any(CreateTodoRequest.class), any());
    }

    // ==================== 租户信息缺失路径 ====================

    /**
     * 异常路径：缺少 X-Tenant-Id 时 Service 抛出 TODO_003，接口返回 HTTP 200 + 业务错误码
     */
    @Test
    void should_returnTodo003_when_tenantIdHeaderIsMissing() throws Exception {
        // Arrange
        when(todoService.createTodo(any(CreateTodoRequest.class), isNull()))
                .thenThrow(new BusinessException(TodoErrorCode.TENANT_INFO_MISSING,
                        TodoErrorCode.MSG_TENANT_INFO_MISSING));

        // Act
        MvcResult mvcResult = mockMvc.perform(post(CREATE_TODO_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRequestBody(NAME, DESCRIPTION)))
                .andExpect(status().isOk())
                .andReturn();

        // Assert
        JsonNode body = readResponseBody(mvcResult);
        assertThat(body.path("code").asText()).isEqualTo(TodoErrorCode.TENANT_INFO_MISSING);
        assertThat(body.path("msg").asText()).isEqualTo(TodoErrorCode.MSG_TENANT_INFO_MISSING);
        assertThat(body.path("data").isNull()).isTrue();
    }

    /**
     * 构造合法的请求体 JSON
     *
     * @param name        事项名称
     * @param description 事项描述
     * @return 请求体 JSON 字符串
     * @throws Exception 序列化失败时抛出
     */
    private String buildRequestBody(String name, String description) throws Exception {
        CreateTodoRequest request = new CreateTodoRequest();
        request.setName(name);
        request.setDescription(description);
        return objectMapper.writeValueAsString(request);
    }

    /**
     * 按 UTF-8 解析响应体，避免默认字符集导致的提示信息乱码
     *
     * @param mvcResult MockMvc 执行结果
     * @return 响应体 JSON 树
     * @throws Exception 解析失败时抛出
     */
    private JsonNode readResponseBody(MvcResult mvcResult) throws Exception {
        return objectMapper.readTree(mvcResult.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    /**
     * 构造 Service 返回的待办事项数据传输对象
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
