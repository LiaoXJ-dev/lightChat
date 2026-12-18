package com.lxj.MKF.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.lxj.MKF.module.user.entity.po.UserMessageSummary;
import com.lxj.MKF.module.user.mapper.UserMessageSummaryMapper;
import com.lxj.MKF.module.user.service.UserMessageSummaryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserMessageSummaryServiceImpl
        extends ServiceImpl<UserMessageSummaryMapper, UserMessageSummary>
        implements UserMessageSummaryService {

    @Override
    public UserMessageSummary getByUserId(Long userId) {
        if (userId == null) {
            return null;
        }

        return this.getOne(
                new LambdaQueryWrapper<UserMessageSummary>()
                        .eq(UserMessageSummary::getUserId, userId)
                        .last("LIMIT 1")
        );
    }

    @Override
    public UserMessageSummary initSummary(Long userId) {
        UserMessageSummary summary = getByUserId(userId);

        if (summary != null) {
            return summary;
        }

        summary = new UserMessageSummary();
        summary.setUserId(userId);
        summary.setCommentCount(0);
        summary.setLikeCount(0);
        summary.setFollowerCount(0);
        summary.setMessageCount(0);
        summary.setFriendApplyCount(0);
        summary.setCreatedAt(LocalDateTime.now());
        summary.setUpdatedAt(LocalDateTime.now());

        this.save(summary);
        return summary;
    }

    @Override
    public boolean addSummary(UserMessageSummary summary) {
        if (summary == null || summary.getUserId() == null) {
            throw new RuntimeException("用户 ID 不能为空");
        }

        UserMessageSummary exist = getByUserId(summary.getUserId());
        if (exist != null) {
            throw new RuntimeException("该用户的消息汇总数据已存在");
        }

        if (summary.getCommentCount() == null) {
            summary.setCommentCount(0);
        }
        if (summary.getLikeCount() == null) {
            summary.setLikeCount(0);
        }
        if (summary.getFollowerCount() == null) {
            summary.setFollowerCount(0);
        }
        if (summary.getMessageCount() == null) {
            summary.setMessageCount(0);
        }
        if (summary.getFriendApplyCount() == null) {
            summary.setFriendApplyCount(0);
        }

        summary.setCreatedAt(LocalDateTime.now());
        summary.setUpdatedAt(LocalDateTime.now());

        return this.save(summary);
    }

    @Override
    public boolean updateSummary(UserMessageSummary summary) {
        if (summary == null || summary.getId() == null) {
            throw new RuntimeException("汇总记录 ID 不能为空");
        }

        summary.setUpdatedAt(LocalDateTime.now());
        return this.updateById(summary);
    }

    @Override
    public boolean deleteById(Long id) {
        if (id == null) {
            return false;
        }
        return this.removeById(id);
    }

    @Override
    public boolean deleteByUserId(Long userId) {
        if (userId == null) {
            return false;
        }

        return this.remove(
                new LambdaQueryWrapper<UserMessageSummary>()
                        .eq(UserMessageSummary::getUserId, userId)
        );
    }

    @Override
    public void increaseCount(Long userId, String type, Integer count) {
        if (userId == null || type == null || count == null || count <= 0) {
            return;
        }

        // 不存在则初始化
        UserMessageSummary summary = initSummary(userId);

        LambdaUpdateWrapper<UserMessageSummary> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserMessageSummary::getUserId, userId)
                .set(UserMessageSummary::getUpdatedAt, LocalDateTime.now());

        switch (type) {
            case "COMMENT" -> wrapper.setSql(
                    "comment_count = comment_count + " + count
            );
            case "LIKE" -> wrapper.setSql(
                    "like_count = like_count + " + count
            );
            case "FOLLOW" -> wrapper.setSql(
                    "follower_count = follower_count + " + count
            );
            case "MESSAGE" -> wrapper.setSql(
                    "message_count = message_count + " + count
            );
            case "FRIEND_APPLY" -> wrapper.setSql(
                    "friend_apply_count = friend_apply_count + " + count
            );
            default -> throw new RuntimeException("不支持的消息类型：" + type);
        }

        this.update(wrapper);
    }

    @Override
    public void decreaseCount(Long userId, String type, Integer count) {
        if (userId == null || type == null || count == null || count <= 0) {
            return;
        }

        UserMessageSummary summary = getByUserId(userId);
        if (summary == null) {
            return;
        }

        LambdaUpdateWrapper<UserMessageSummary> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserMessageSummary::getUserId, userId)
                .set(UserMessageSummary::getUpdatedAt, LocalDateTime.now());

        switch (type) {
            case "COMMENT" -> wrapper.setSql(
                    "comment_count = GREATEST(comment_count - " + count + ", 0)"
            );
            case "LIKE" -> wrapper.setSql(
                    "like_count = GREATEST(like_count - " + count + ", 0)"
            );
            case "FOLLOW" -> wrapper.setSql(
                    "follower_count = GREATEST(follower_count - " + count + ", 0)"
            );
            case "MESSAGE" -> wrapper.setSql(
                    "message_count = GREATEST(message_count - " + count + ", 0)"
            );
            case "FRIEND_APPLY" -> wrapper.setSql(
                    "friend_apply_count = GREATEST(friend_apply_count - " + count + ", 0)"
            );
            default -> throw new RuntimeException("不支持的消息类型：" + type);
        }

        this.update(wrapper);
    }
}
