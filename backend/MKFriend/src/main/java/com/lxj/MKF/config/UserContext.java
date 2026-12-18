package com.lxj.MKF.config;

import com.lxj.MKF.module.user.entity.po.User;

public class UserContext {

    private static final ThreadLocal<User> CURRENT_USER = new ThreadLocal<>();

    /**
     * 设置当前登录用户
     */
    public static void setCurrentUser(User user) {
        CURRENT_USER.set(user);
    }

    /**
     * 获取当前登录用户
     */
    public static User getCurrentUser() {
        return CURRENT_USER.get();
    }

    /**
     * 获取当前用户 ID
     */
    public static Long getCurrentUserId() {
        User user = CURRENT_USER.get();
        return user == null ? null : user.getId();
    }

    /**
     * 清除当前用户，防止内存泄漏
     */
    public static void clear() {
        CURRENT_USER.remove();
    }
}
