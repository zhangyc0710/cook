package com.xhermit.xorder.util;

import com.xhermit.xorder.domain.po.SysUserPO;

/**
 * 用户上下文：存储当前请求的用户信息（ThreadLocal隔离）
 */
public class UserContext {
    private static final ThreadLocal<SysUserPO> USER_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setUser(SysUserPO user) {
        USER_THREAD_LOCAL.set(user);
    }

    /**
     * 获取当前用户
     */
    public static SysUserPO getUser() {
        return USER_THREAD_LOCAL.get();
    }

    /**
     * 清理ThreadLocal（防止内存泄漏）
     */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }
}