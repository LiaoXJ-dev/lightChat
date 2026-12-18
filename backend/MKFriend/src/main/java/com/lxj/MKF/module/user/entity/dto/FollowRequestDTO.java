package com.lxj.MKF.module.user.entity.dto;

import lombok.Data;

/**
 * 关注/取消关注请求参数
 */
@Data
public class FollowRequestDTO {

    /**
     * 被关注用户ID
     */
    private Long targetUserId;
}
