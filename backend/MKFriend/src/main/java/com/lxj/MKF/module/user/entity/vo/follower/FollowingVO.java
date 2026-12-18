package com.lxj.MKF.module.user.entity.vo.follower;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 我的关注列表返回对象
 */
@Data
public class FollowingVO {

    /**
     * 关注关系ID
     */
    private Long followId;

    /**
     * 被关注用户ID
     */
    private Long userId;

    /**
     * 被关注用户昵称
     */
    private String username;

    /**
     * 被关注用户头像
     */
    private String image;

    /**
     * 关注时间
     */
    private LocalDateTime createdAt;

    /**
     * 对方是否关注我
     */
    private Boolean followedByTarget;

    /**
     * 是否互相关注
     */
    private Boolean mutualFollow;
}
