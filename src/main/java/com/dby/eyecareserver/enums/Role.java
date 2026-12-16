package com.dby.eyecareserver.enums;

/**
 * 用户角色。USER=普通用户，ADMIN=管理员。
 */
public enum Role {
    USER,
    ADMIN;

    public static boolean isAdmin(String role) {
        return ADMIN.name().equalsIgnoreCase(role);
    }
}
