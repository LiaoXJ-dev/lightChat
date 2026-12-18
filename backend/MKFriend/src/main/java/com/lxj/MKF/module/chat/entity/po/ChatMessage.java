package com.lxj.MKF.module.chat.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 私信消息实体类
 * 对应数据库表：chat_message
 */
@Data
@TableName("chat_message")
public class ChatMessage {

    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 会话 ID
     */
    @TableField("session_id")
    private Long sessionId;

    /**
     * 发送者 ID
     */
    @TableField("sender_id")
    private Long senderId;

    /**
     * 接收者 ID
     */
    @TableField("receiver_id")
    private Long receiverId;

    /**
     * 消息内容
     */
    @TableField("content")
    private String content;

    /**
     * 消息类型：1 文本，2 图片，3 视频
     */
    @TableField("msg_type")
    private Integer msgType;

    /**
     * 消息状态：0 待发送，1 已发送，2 已送达，3 已读
     */
    @TableField("status")
    private Integer status;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
