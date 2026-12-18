package com.lxj.MKF.module.chat.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话列表返回对象
 */
@Data
public class ChatSessionVO {

    /**
     * 会话 ID
     */
    private Long id;

    /**
     * 对方用户 ID
     */
    private Long otherUserId;

    /**
     * 对方用户名
     */
    private String otherUserName;

    /**
     * 对方头像
     */
    private String otherAvatar;

    /**
     * 最后一条消息
     */
    private String lastMsg;

    /**
     * 最后消息时间
     */
    private LocalDateTime lastTime;

    /**
     * 当前用户未读数量
     */
    private Integer unreadCount;
}
