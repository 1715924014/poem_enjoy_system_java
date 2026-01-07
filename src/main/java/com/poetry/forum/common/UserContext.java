package com.poetry.forum.common;

/**
 * 用户上下文
 * 使用ThreadLocal存储当前请求的用户ID
 *
 * @author Poetry Forum Team
 * @since 2025-12-29
 */
public class UserContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前用户ID
     *
     * @param userId 用户ID
     */
    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    /**
     * 获取当前用户ID
     *
     * @return 用户ID
     */
    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    /**
     * 清除当前用户ID
     */
    public static void clear() {
        USER_ID_HOLDER.remove();
    }

    /**
     * 检查用户是否登录
     *
     * @return true-已登录 false-未登录
     */
    public static boolean isLoggedIn() {
        return USER_ID_HOLDER.get() != null;
    }
}