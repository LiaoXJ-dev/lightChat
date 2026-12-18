package com.lxj.MKF.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.lxj.MKF.module.user.entity.po.UserFriend;
import com.lxj.MKF.module.user.entity.vo.FriendVO;
import com.lxj.MKF.module.user.mapper.UserFriendMapper;
import com.lxj.MKF.module.user.service.UserFriendService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserFriendServiceImpl
        extends ServiceImpl<UserFriendMapper, UserFriend>
        implements UserFriendService {

    @Resource
    private UserFriendMapper userFriendMapper;

    @Override
    public List<FriendVO> getFriendList(Long userId) {
        return userFriendMapper.selectFriendList(userId);
    }

    @Override
    public void addFriend(Long userId, Long friendId, Integer source) {
        if (userId == null || friendId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (userId.equals(friendId)) {
            throw new RuntimeException("不能添加自己为好友");
        }

        // 插入当前用户 -> 好友
        saveOrUpdateFriend(userId, friendId, source);

        // 插入好友 -> 当前用户
        saveOrUpdateFriend(friendId, userId, source);
    }

    private void saveOrUpdateFriend(Long userId, Long friendId, Integer source) {
        LambdaQueryWrapper<UserFriend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFriend::getUserId, userId)
                .eq(UserFriend::getFriendId, friendId);

        UserFriend exist = this.getOne(wrapper);

        LocalDateTime now = LocalDateTime.now();

        if (exist == null) {
            UserFriend friend = new UserFriend();
            friend.setUserId(userId);
            friend.setFriendId(friendId);
            friend.setSource(source == null ? 0 : source);
            friend.setStatus(1);
            friend.setCreatedAt(now);
            friend.setUpdatedAt(now);
            this.save(friend);
        } else {
            exist.setStatus(1);
            exist.setSource(source == null ? exist.getSource() : source);
            exist.setUpdatedAt(now);
            this.updateById(exist);
        }
    }
    @Override
    public FriendVO getFriendDetail(Long userId, Long friendId) {
        if (userId == null || friendId == null) {
            throw new RuntimeException("用户 ID 或好友 ID 不能为空");
        }

        FriendVO friendVO = userFriendMapper.selectFriendDetail(userId, friendId);
        if (friendVO == null) {
            throw new RuntimeException("好友关系不存在或已被删除");
        }

        return friendVO;
    }

    @Override
    public void removeFriend(Long userId, Long friendId) {
        LambdaQueryWrapper<UserFriend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFriend::getUserId, userId)
                .eq(UserFriend::getFriendId, friendId);

        UserFriend friend = this.getOne(wrapper);
        if (friend != null) {
            friend.setStatus(0);
            friend.setUpdatedAt(LocalDateTime.now());
            this.updateById(friend);
        }

        // 双向删除：如果只希望删除自己这边的关系，可去掉下面这段
        LambdaQueryWrapper<UserFriend> reverseWrapper = new LambdaQueryWrapper<>();
        reverseWrapper.eq(UserFriend::getUserId, friendId)
                .eq(UserFriend::getFriendId, userId);

        UserFriend reverse = this.getOne(reverseWrapper);
        if (reverse != null) {
            reverse.setStatus(0);
            reverse.setUpdatedAt(LocalDateTime.now());
            this.updateById(reverse);
        }
    }

    @Override
    public boolean isFriend(Long userId, Long friendId) {
        LambdaQueryWrapper<UserFriend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFriend::getUserId, userId)
                .eq(UserFriend::getFriendId, friendId)
                .eq(UserFriend::getStatus, 1);

        return this.count(wrapper) > 0;
    }
}
