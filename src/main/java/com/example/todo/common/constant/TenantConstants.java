package com.example.todo.common.constant;

/**
 * 租户上下文相关常量
 *
 * <p>租户标识由统一认证网关注入并剥离外部同名请求头（系分 6.4.2.1、假设 A01、限制 L02）。</p>
 *
 * @author AiWork
 * @date 2026/12/10
 */
public final class TenantConstants {

    /** 租户 ID 请求头名称 */
    public static final String TENANT_ID_HEADER = "X-Tenant-Id";

    private TenantConstants() {
    }
}
