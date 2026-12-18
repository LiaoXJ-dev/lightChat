package com.lxj.MKF.module.chat.service;



import com.baomidou.mybatisplus.spring.service.IService;
import com.lxj.MKF.module.chat.entity.dto.SendMessageDTO;
import com.lxj.MKF.module.chat.entity.po.ChatMessage;

import java.util.List;

public interface ChatMessageService extends IService<ChatMessage> {

    /**
     * 发送消息
     *
     * @param senderId 发送者 ID
     * @param dto 消息参数
     * @return 消息实体
     */
    ChatMessage sendMessage(Long senderId, SendMessageDTO dto);

    /**
     * 查询会话聊天记录
     *
     * @param sessionId 会话 ID
     * @return 消息列表
     */
    List<ChatMessage> listMessages(Long sessionId);
}
