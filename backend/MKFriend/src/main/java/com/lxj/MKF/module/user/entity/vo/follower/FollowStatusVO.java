package com.lxj.MKF.module.user.entity.vo.follower;

import lombok.Data;

/**
 * 关注状态返回对象
 */
@Data
public class FollowStatusVO {

    /**
     * 当前用户是否已关注目标用户
     */
    private Boolean followed;

    /**
     * 目标用户是否关注当前用户
     */
    private Boolean followedByTarget;

    /**
     * 是否互相关注
     */
    private Boolean mutualFollow;
}
