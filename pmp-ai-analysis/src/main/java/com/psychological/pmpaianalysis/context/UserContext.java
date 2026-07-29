package com.psychological.pmpaianalysis.context;

/**
 * 用户上下文信息载体
 * 在 WebFlux 环境下通过显式参数传递，不使用 ThreadLocal
 */
public class UserContext {

    private final Long userId;
    private final Long roleId;

    public UserContext(Long userId, Long roleId) {
        this.userId = userId;
        this.roleId = roleId;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getRoleId() {
        return roleId;
    }
}
