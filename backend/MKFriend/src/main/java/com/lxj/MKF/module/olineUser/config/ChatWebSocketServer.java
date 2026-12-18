package com.lxj.MKF.module.olineUser.config;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

@Component
@ServerEndpoint("/ws/chat/{userId}")
public class ChatWebSocketServer {

    private static final OnlineUserManager onlineUserManager =
            new OnlineUserManager();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        onlineUserManager.add(userId, session);
        System.out.println("用户上线：" + userId);
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") Long userId) {
        onlineUserManager.remove(userId, session);
        System.out.println("用户下线：" + userId);
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        // 后续处理聊天消息
        System.out.println("收到消息：" + message);
    }
}
