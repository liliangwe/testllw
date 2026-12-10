package com.example.todo.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis 配置：注册数据访问接口
 *
 * @author AiWork
 * @date 2026/12/10
 */
@Configuration
@MapperScan("com.example.todo.dao.mapper")
public class MybatisConfig {
}
