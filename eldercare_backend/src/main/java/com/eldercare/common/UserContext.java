package com.eldercare.common;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前登录用户上下文（由 JWT 拦截器填充，请求结束后清理）
 */
public final class UserContext {

    private UserContext() {
    }

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    /**
     * 当前登录用户信息
     */
    @Data
    @AllArgsConstructor
    public static class LoginUser {
        private Long userId;
        private String username;
        private Integer role;
    }

    public static void set(Long userId, String username, Integer role) {
        HOLDER.set(new LoginUser(userId, username, role));
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getUserId();
    }

    public static String getUsername() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getUsername();
    }

    public static Integer getRole() {
        LoginUser u = HOLDER.get();
        return u == null ? null : u.getRole();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
