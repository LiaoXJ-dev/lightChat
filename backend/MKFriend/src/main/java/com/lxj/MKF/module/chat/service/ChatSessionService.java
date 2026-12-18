package com.lxj.MKF.module.chat.service;


import com.baomidou.mybatisplus.spring.service.IService;
import com.lxj.MKF.module.chat.entity.po.ChatSession;
import com.lxj.MKF.module.chat.entity.vo.ChatSessionVO;

import java.util.List;

public interface ChatSessionService extends IService<ChatSession> {

    List<ChatSessionVO> listSessions(Long userId);

    Integer countUnreadByUserId(Long userId);

    ChatSession getLatestSession(Long userId);

    void markRead(Long sessionId, Long userId);

    void updateLastMessage(Long sessionId, Long senderId, String content, Integer msgType);

    ChatSession getOrCreateSession(Long userId, Long friendId);
}
