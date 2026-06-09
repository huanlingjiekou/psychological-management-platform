package com.psychological.common.web.util;

public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> ROLE_ID_HOLDER = new ThreadLocal<>();

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static void setRoleId(Long roleId) {
        ROLE_ID_HOLDER.set(roleId);
    }

    public static Long getRoleId() {
        return ROLE_ID_HOLDER.get();
    }

    public static void clear() {
        USER_ID_HOLDER.remove();
        ROLE_ID_HOLDER.remove();
    }
}
