package com.dby.eyecareserver.security;

import com.dby.eyecareserver.common.BusinessException;
import com.dby.eyecareserver.common.ErrorCode;
import com.dby.eyecareserver.enums.Role;

/**
 * 当前登录用户上下文（ThreadLocal）。
 * <p>
 * 由 AuthInterceptor 在请求进入时写入、请求结束时清理。
 * controller/service 通过 UserContext 获取当前用户，绝不信任前端传入的 userId。
 * </p>
 */
public final class UserContext {

    private UserContext() {
    }

    public record Principal(Integer id, String username, String role) {
        public boolean isAdmin() {
            return Role.isAdmin(role);
        }
    }

    private static final ThreadLocal<Principal> HOLDER = new ThreadLocal<>();

    public static void set(Principal principal) {
        HOLDER.set(principal);
    }

    public static Principal get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    /** 获取当前登录用户ID，未登录直接抛 401（正常情况下拦截器已拦截） */
    public static Integer requireUserId() {
        Principal p = HOLDER.get();
        if (p == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "未登录或登录已失效");
        }
        return p.id();
    }

    public static boolean isAdmin() {
        Principal p = HOLDER.get();
        return p != null && p.isAdmin();
    }

    public static Integer currentUserIdOrNull() {
        Principal p = HOLDER.get();
        return p == null ? null : p.id();
    }
}
