package com.lxj.MKF.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lxj.MKF.module.user.entity.dto.FollowRequestDTO;
import com.lxj.MKF.module.user.entity.po.User;
import com.lxj.MKF.module.user.entity.po.UserFollow;
import com.lxj.MKF.module.user.entity.vo.follower.FollowStatusVO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowerVO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowingVO;
import com.lxj.MKF.module.user.mapper.UserFollowMapper;
import com.lxj.MKF.module.user.mapper.UserMapper;
import com.lxj.MKF.module.user.service.UserFollowService;

import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserFollowServiceImpl implements UserFollowService {

    @Resource
    private UserFollowMapper userFollowMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public FollowStatusVO follow(Long currentUserId, FollowRequestDTO dto) {
        Long targetUserId = dto.getTargetUserId();

        if (currentUserId == null || targetUserId == null) {
            throw new RuntimeException("用户ID不能为空");
        }

        if (currentUserId.equals(targetUserId)) {
            throw new RuntimeException("不能关注自己");
        }

        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new RuntimeException("被关注用户不存在");
        }

        UserFollow exist = userFollowMapper.selectOne(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getUserId, currentUserId)
                        .eq(UserFollow::getFollowUserId, targetUserId)
                        .last("LIMIT 1")
        );

        if (exist == null) {
            UserFollow userFollow = new UserFollow();
            userFollow.setUserId(currentUserId);
            userFollow.setFollowUserId(targetUserId);
            userFollow.setCreatedAt(LocalDateTime.now());
            userFollowMapper.insert(userFollow);
        }

        return getFollowStatus(currentUserId, targetUserId);
    }

    @Override
    public FollowStatusVO unfollow(Long currentUserId, FollowRequestDTO dto) {
        Long targetUserId = dto.getTargetUserId();

        if (currentUserId == null || targetUserId == null) {
            throw new RuntimeException("用户ID不能为空");
        }

        userFollowMapper.delete(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getUserId, currentUserId)
                        .eq(UserFollow::getFollowUserId, targetUserId)
        );

        return getFollowStatus(currentUserId, targetUserId);
    }

    @Override
    public FollowStatusVO getFollowStatus(Long currentUserId, Long targetUserId) {
        FollowStatusVO vo = new FollowStatusVO();

        if (currentUserId == null || targetUserId == null) {
            vo.setFollowed(false);
            vo.setFollowedByTarget(false);
            vo.setMutualFollow(false);
            return vo;
        }

        //  判断是否关注
        boolean followed = isFollowed(currentUserId, targetUserId);

        //  判断是否被关注
        boolean followedByTarget = isFollowed(targetUserId, currentUserId);

        vo.setFollowed(followed);
        vo.setFollowedByTarget(followedByTarget);
        vo.setMutualFollow(followed && followedByTarget);

        return vo;
    }

    @Override
    public List<FollowerVO> getFollowerList(Long currentUserId) {
        // 查询谁关注了当前用户：follow_user_id = currentUserId
        List<UserFollow> followList = userFollowMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowUserId, currentUserId)
                        .orderByDesc(UserFollow::getCreatedAt)
        );

        if (followList.isEmpty()) {
            return Collections.emptyList();
        }

        // 粉丝用户ID集合
        List<Long> followerIds = followList.stream()
                .map(UserFollow::getUserId)
                .distinct()
                .collect(Collectors.toList());

        // 批量查询粉丝信息
        Map<Long, User> userMap = getUserMap(followerIds);

        // 查询当前用户关注了哪些粉丝
        List<UserFollow> myFollowList = userFollowMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getUserId, currentUserId)
                        .in(UserFollow::getFollowUserId, followerIds)
        );

        Map<Long, Boolean> followedMap = myFollowList.stream()
                .collect(Collectors.toMap(
                        UserFollow::getFollowUserId,
                        item -> true,
                        (a, b) -> a
                ));

        List<FollowerVO> result = new ArrayList<>();

        for (UserFollow follow : followList) {
            Long followerId = follow.getUserId();
            User user = userMap.get(followerId);

            FollowerVO vo = new FollowerVO();
            vo.setFollowId(follow.getId());
            vo.setUserId(followerId);
            vo.setCreatedAt(follow.getCreatedAt());

            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setImage(user.getImage());
            }

            Boolean followed = followedMap.getOrDefault(followerId, false);
            vo.setFollowed(followed);
            vo.setMutualFollow(followed);

            result.add(vo);
        }

        return result;
    }

    @Override
    public List<FollowingVO> getFollowingList(Long currentUserId) {
        // 查询当前用户关注了谁：user_id = currentUserId
        List<UserFollow> followList = userFollowMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getUserId, currentUserId)
                        .orderByDesc(UserFollow::getCreatedAt)
        );

        if (followList.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> followingIds = followList.stream()
                .map(UserFollow::getFollowUserId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = getUserMap(followingIds);

        // 查询这些用户是否关注了当前用户
        List<UserFollow> followerList = userFollowMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowUserId, currentUserId)
                        .in(UserFollow::getUserId, followingIds)
        );

        Map<Long, Boolean> followedByTargetMap = followerList.stream()
                .collect(Collectors.toMap(
                        UserFollow::getUserId,
                        item -> true,
                        (a, b) -> a
                ));

        List<FollowingVO> result = new ArrayList<>();

        for (UserFollow follow : followList) {
            Long targetUserId = follow.getFollowUserId();
            User user = userMap.get(targetUserId);

            FollowingVO vo = new FollowingVO();
            vo.setFollowId(follow.getId());
            vo.setUserId(targetUserId);
            vo.setCreatedAt(follow.getCreatedAt());

            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setImage(user.getImage());
            }

            Boolean followedByTarget = followedByTargetMap.getOrDefault(targetUserId, false);
            vo.setFollowedByTarget(followedByTarget);
            vo.setMutualFollow(followedByTarget);

            result.add(vo);
        }

        return result;
    }

    @Override
    public List<FollowingVO> getMutualFollowList(Long currentUserId) {
        // 先查询我关注的人
        List<UserFollow> myFollowList = userFollowMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getUserId, currentUserId)
                        .orderByDesc(UserFollow::getCreatedAt)
        );

        if (myFollowList.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> followingIds = myFollowList.stream()
                .map(UserFollow::getFollowUserId)
                .distinct()
                .collect(Collectors.toList());

        // 查询这些人中谁也关注了我
        List<UserFollow> mutualList = userFollowMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowUserId, currentUserId)
                        .in(UserFollow::getUserId, followingIds)
        );

        if (mutualList.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> mutualUserIds = mutualList.stream()
                .map(UserFollow::getUserId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = getUserMap(mutualUserIds);

        List<FollowingVO> result = new ArrayList<>();

        for (UserFollow follow : myFollowList) {
            Long targetUserId = follow.getFollowUserId();

            if (!mutualUserIds.contains(targetUserId)) {
                continue;
            }

            User user = userMap.get(targetUserId);

            FollowingVO vo = new FollowingVO();
            vo.setFollowId(follow.getId());
            vo.setUserId(targetUserId);
            vo.setCreatedAt(follow.getCreatedAt());
            vo.setFollowedByTarget(true);
            vo.setMutualFollow(true);

            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setImage(user.getImage());
            }

            result.add(vo);
        }

        return result;
    }

    @Override
    public Long getFollowerCount(Long userId) {
        return userFollowMapper.selectCount(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getFollowUserId, userId)
        );
    }

    @Override
    public Long getFollowingCount(Long userId) {
        return userFollowMapper.selectCount(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getUserId, userId)
        );
    }

    /**
     * 判断 currentUserId 是否关注 targetUserId
     */
    private boolean isFollowed(Long currentUserId, Long targetUserId) {
        System.out.println("我的用户id和目标用户id" +currentUserId+"哈哈哈哈哈"+targetUserId);
        if (currentUserId == null || targetUserId == null) {
            return false;
        }

        Long count = userFollowMapper.selectCount(
                new LambdaQueryWrapper<UserFollow>()
                        .eq(UserFollow::getUserId, currentUserId)
                        .eq(UserFollow::getFollowUserId, targetUserId)
        );

        return count > 0;
    }

    /**
     * 批量查询用户信息并转成 Map
     */
    private Map<Long, User> getUserMap(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<User> users = userMapper.selectByIds(userIds);

        return users.stream()
                .collect(Collectors.toMap(
                        User::getId,
                        user -> user,
                        (a, b) -> a
                ));
    }
}
