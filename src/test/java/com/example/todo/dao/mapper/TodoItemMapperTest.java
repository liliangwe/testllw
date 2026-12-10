package com.example.todo.dao.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.todo.dao.entity.TodoItemDO;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * {@link TodoItemMapper} 持久层集成测试
 *
 * <p>基于 H2 内存数据库（MySQL 兼容模式）验证 Mapper XML 的 INSERT 列名、自增主键回填以及建表脚本，
 * 覆盖单元测试与 {@code @WebMvcTest} 切片测试无法触及的真实持久化行为。</p>
 *
 * @author AiWork
 * @date 2026/12/10
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
class TodoItemMapperTest {

    /** 测试租户 ID */
    private static final String TENANT_ID = "tenant_0001";

    /** 测试事项名称 */
    private static final String NAME = "完成系分设计文档";

    /** 测试事项描述 */
    private static final String DESCRIPTION = "完成待办事项模块的系分设计并输出 design.md";

    /** 测试创建时间 */
    private static final LocalDateTime GMT_CREATE = LocalDateTime.of(2026, 12, 10, 10, 0, 0);

    /** 测试修改时间 */
    private static final LocalDateTime GMT_MODIFIED = LocalDateTime.of(2026, 12, 10, 10, 0, 0);

    /** 写入成功的受影响行数 */
    private static final int AFFECTED_ROWS_SUCCESS = 1;

    @Autowired
    private TodoItemMapper todoItemMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 验证新增待办事项时 INSERT 列名与数据库表结构一致，且自增主键回填至 id
     */
    @Test
    void should_insertAndBackfillId_when_saveTodoItem() {
        // given
        TodoItemDO todoItemDO = new TodoItemDO();
        todoItemDO.setTenantId(TENANT_ID);
        todoItemDO.setName(NAME);
        todoItemDO.setDescription(DESCRIPTION);
        todoItemDO.setGmtCreate(GMT_CREATE);
        todoItemDO.setGmtModified(GMT_MODIFIED);

        // when
        int affectedRows = todoItemMapper.saveTodoItem(todoItemDO);

        // then：受影响行数与 useGeneratedKeys 回填的主键
        assertThat(affectedRows).isEqualTo(AFFECTED_ROWS_SUCCESS);
        Long savedId = todoItemDO.getId();
        assertThat(savedId).isNotNull().isPositive();

        // then：按主键回查，逐项校验写入值
        Object[] savedRow = jdbcTemplate.queryForObject(
                "SELECT tenant_id, name, description, gmt_create, gmt_modified FROM todo_item WHERE id = ?",
                (rs, rowNum) -> new Object[]{
                        rs.getString("tenant_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getTimestamp("gmt_create"),
                        rs.getTimestamp("gmt_modified")
                },
                savedId);
        assertThat(savedRow).isNotNull();
        assertThat(savedRow[0]).isEqualTo(TENANT_ID);
        assertThat(savedRow[1]).isEqualTo(NAME);
        assertThat(savedRow[2]).isEqualTo(DESCRIPTION);
        assertThat(((Timestamp) savedRow[3]).toLocalDateTime()).isEqualTo(GMT_CREATE);
        assertThat(((Timestamp) savedRow[4]).toLocalDateTime()).isEqualTo(GMT_MODIFIED);
    }
}
