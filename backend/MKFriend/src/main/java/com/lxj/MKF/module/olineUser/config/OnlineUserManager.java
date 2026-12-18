package com.lxj.MKF.module.olineUser.config;

import jakarta.websocket.Session;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class OnlineUserManager {

    /**
     * 在线用户集合：userId -> jakarta.websocket.Session
     */
    private final ConcurrentMap<Long, Session> onlineUsers =
            new ConcurrentHashMap<>();

    /**
     * 用户上线
     */
    public void add(Long userId, Session session) {
        onlineUsers.put(userId, session);
    }

    /**
     * 用户下线
     */
    public void remove(Long userId, Session session) {
        Session current = onlineUsers.get(userId);

        if (current != null && current.equals(session)) {
            onlineUsers.remove(userId);
        }
    }

    /**
     * 判断用户是否在线
     */
    public boolean isOnline(Long userId) {
        if (userId == null) {
            return false;
        }

        Session session = onlineUsers.get(userId);

        return session != null && session.isOpen();
    }

    /**
     * 获取在线会话
     */
    public Session getSession(Long userId) {
        return onlineUsers.get(userId);
    }
}
