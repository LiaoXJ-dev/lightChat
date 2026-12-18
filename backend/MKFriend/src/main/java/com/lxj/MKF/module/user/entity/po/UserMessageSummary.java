package com.lxj.MKF.module.user.entity.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_message_summary")
public class UserMessageSummary {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户 ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 互动评论数量
     */
    @TableField("comment_count")
    private Integer commentCount;

    /**
     * 收到的赞数量
     */
    @TableField("like_count")
    private Integer likeCount;

    /**
     * 新增粉丝数量
     */
    @TableField("follower_count")
    private Integer followerCount;

    /**
     * 私信消息数量
     */
    @TableField("message_count")
    private Integer messageCount;

    /**
     * 朋友申请数量
     */
    @TableField("friend_apply_count")
    private Integer friendApplyCount;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
