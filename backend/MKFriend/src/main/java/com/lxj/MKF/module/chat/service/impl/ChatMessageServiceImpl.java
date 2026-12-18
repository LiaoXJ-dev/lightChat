package com.lxj.MKF.module.chat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.lxj.MKF.module.chat.entity.dto.SendMessageDTO;
import com.lxj.MKF.module.chat.entity.po.ChatMessage;
import com.lxj.MKF.module.chat.entity.po.ChatSession;
import com.lxj.MKF.module.chat.mapper.ChatMessageMapper;
import com.lxj.MKF.module.chat.service.ChatMessageService;
import com.lxj.MKF.module.chat.service.ChatSessionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatMessageServiceImpl
        extends ServiceImpl<ChatMessageMapper, ChatMessage>
        implements ChatMessageService {

    @Resource
    private ChatSessionService chatSessionService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage sendMessage(Long senderId, SendMessageDTO dto) {
        if (dto.getReceiverId() == null) {
            throw new RuntimeException("接收者 ID 不能为空");
        }

        if (dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new RuntimeException("消息内容不能为空");
        }

        if (senderId.equals(dto.getReceiverId())) {
            throw new RuntimeException("不能给自己发送消息");
        }

        // 获取或创建会话
        ChatSession session = chatSessionService.getOrCreateSession(senderId, dto.getReceiverId());

        // 保存消息
        ChatMessage message = new ChatMessage();
        message.setSessionId(session.getId());
        message.setSenderId(senderId);
        message.setReceiverId(dto.getReceiverId());
        message.setContent(dto.getContent());
        message.setMsgType(dto.getMsgType() == null ? 1 : dto.getMsgType());
        message.setStatus(1);
        message.setCreatedAt(LocalDateTime.now());

        this.save(message);

        // 更新会话最后消息和接收者未读数
        chatSessionService.updateLastMessage(
                session.getId(),
                senderId,
                dto.getContent(),
                message.getMsgType()
        );

        return message;
    }

    @Override
    public List<ChatMessage> listMessages(Long sessionId) {
        LambdaQueryWrapper<ChatMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatMessage::getSessionId, sessionId)
                .orderByAsc(ChatMessage::getCreatedAt);

        return this.list(wrapper);
    }
}
