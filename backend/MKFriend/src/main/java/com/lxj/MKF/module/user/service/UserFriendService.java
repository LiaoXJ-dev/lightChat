package com.lxj.MKF.module.user.service;


import com.baomidou.mybatisplus.spring.service.IService;
import com.lxj.MKF.module.user.entity.po.UserFriend;
import com.lxj.MKF.module.user.entity.vo.FriendVO;

import java.util.List;

public interface UserFriendService extends IService<UserFriend> {

    /**
     * 获取好友列表
     */
    List<FriendVO> getFriendList(Long userId);

    /**
     * 添加好友（双向关系）
     *
     * @param userId   当前用户 ID
     * @param friendId 好友 ID
     * @param source   来源
     */
    void addFriend(Long userId, Long friendId, Integer source);

    /**
     * 删除好友（逻辑删除，将 status 改为 0）
     */
    void removeFriend(Long userId, Long friendId);
    /**
     * 查询当前用户的某个好友信息
     *
     * @param userId   当前登录用户 ID
     * @param friendId 好友用户 ID
     * @return 好友信息
     */
    FriendVO getFriendDetail(Long userId, Long friendId);

    /**
     * 判断是否为好友
     */
    boolean isFriend(Long userId, Long friendId);
}
