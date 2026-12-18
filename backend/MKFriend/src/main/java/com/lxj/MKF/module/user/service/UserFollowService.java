package com.lxj.MKF.module.user.service;



import com.lxj.MKF.module.user.entity.dto.FollowRequestDTO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowStatusVO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowerVO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowingVO;

import java.util.List;

public interface UserFollowService {

    /**
     * 关注用户
     */
    FollowStatusVO follow(Long currentUserId, FollowRequestDTO dto);

    /**
     * 取消关注
     */
    FollowStatusVO unfollow(Long currentUserId, FollowRequestDTO dto);

    /**
     * 查询关注状态
     */
    FollowStatusVO getFollowStatus(Long currentUserId, Long targetUserId);

    /**
     * 查询我的粉丝列表
     */
    List<FollowerVO> getFollowerList(Long currentUserId);

    /**
     * 查询我的关注列表
     */
    List<FollowingVO> getFollowingList(Long currentUserId);

    /**
     * 查询互相关注列表
     */
    List<FollowingVO> getMutualFollowList(Long currentUserId);

    /**
     * 查询粉丝数量
     */
    Long getFollowerCount(Long userId);

    /**
     * 查询关注数量
     */
    Long getFollowingCount(Long userId);
}
