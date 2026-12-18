package com.lxj.MKF.module.chat.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 私信会话实体类
 * 对应数据库表：chat_session
 */
@Data
@TableName("chat_session")
public class ChatSession {

    /**
     * 主键 ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户 1 ID
     */
    @TableField("user1_id")
    private Long user1Id;

    /**
     * 用户 2 ID
     */
    @TableField("user2_id")
    private Long user2Id;

    /**
     * 最后一条消息内容
     */
    @TableField("last_msg")
    private String lastMsg;

    /**
     * 最后消息时间
     */
    @TableField("last_time")
    private LocalDateTime lastTime;

    /**
     * 用户 1 未读消息数量
     */
    @TableField("user1_unread")
    private Integer user1Unread;

    /**
     * 用户 2 未读消息数量
     */
    @TableField("user2_unread")
    private Integer user2Unread;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
