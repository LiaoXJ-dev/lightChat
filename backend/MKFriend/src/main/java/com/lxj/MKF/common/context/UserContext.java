package com.lxj.MKF.common.context;


import com.lxj.MKF.module.user.entity.po.User;

public class UserContext {
    private static final ThreadLocal<User> USER_THREAD_LOCAL = new ThreadLocal<>();

    public static void saveUser(User user) {
        USER_THREAD_LOCAL.set(user);
    }

    public static User getUser() {
        return USER_THREAD_LOCAL.get();
    }

    public static Long getUserId() {
        User user = getUser();
        return user == null ? null : user.getId();
    }

    // ✅ 必须清理！线程池复用，不清理会串用户
    public static void remove() {
        USER_THREAD_LOCAL.remove();
    }
}
