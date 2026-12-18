package com.lxj.MKF.module.user.entity.vo.follower;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 粉丝列表返回对象
 */
@Data
public class FollowerVO {

    /**
     * 关注关系ID
     */
    private Long followId;

    /**
     * 粉丝用户ID
     */
    private Long userId;

    /**
     * 粉丝昵称
     */
    private String username;

    /**
     * 粉丝头像
     */
    private String image;

    /**
     * 关注时间
     */
    private LocalDateTime createdAt;

    /**
     * 当前登录用户是否关注该粉丝
     */
    private Boolean followed;

    /**
     * 是否互相关注
     */
    private Boolean mutualFollow;
}
