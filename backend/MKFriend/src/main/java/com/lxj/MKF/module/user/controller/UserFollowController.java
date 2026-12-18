package com.lxj.MKF.module.user.controller;

import com.lxj.MKF.common.context.UserContext;
import com.lxj.MKF.common.result.Result;
import com.lxj.MKF.module.user.entity.dto.FollowRequestDTO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowStatusVO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowerVO;
import com.lxj.MKF.module.user.entity.vo.follower.FollowingVO;
import com.lxj.MKF.module.user.service.UserFollowService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/follow")
public class UserFollowController {

    @Resource
    private UserFollowService userFollowService;

    /**
     * 关注用户
     */
    @PostMapping
    public Result<FollowStatusVO> follow(@RequestBody FollowRequestDTO dto) {
        Long currentUserId = getCurrentUserId();
        System.out.println("我的用户id："+currentUserId+"目标id："+dto.getTargetUserId());
        FollowStatusVO statusVO = userFollowService.follow(currentUserId, dto);
        return Result.success(statusVO);
    }

    /**
     * 取消关注
     */
    @DeleteMapping
    public Result<FollowStatusVO> unfollow(@RequestBody FollowRequestDTO dto) {
        Long currentUserId = getCurrentUserId();
        FollowStatusVO statusVO = userFollowService.unfollow(currentUserId, dto);
        return Result.success(statusVO);
    }

    /**
     * 查询关注状态
     */
    @GetMapping("/status")
    public Result<FollowStatusVO> getFollowStatus(@RequestParam Long targetUserId) {
        Long currentUserId = getCurrentUserId();
        System.out.println("关注状态！！！！我的用户id："+currentUserId+"目标id："+targetUserId);

        FollowStatusVO statusVO = userFollowService.getFollowStatus(currentUserId, targetUserId);
        return Result.success(statusVO);
    }

    /**
     * 我的关注列表
     */
    @GetMapping("/following")
    public Result<List<FollowingVO>> getFollowingList() {
        Long currentUserId = getCurrentUserId();
        List<FollowingVO> list = userFollowService.getFollowingList(currentUserId);
        return Result.success(list);
    }

    /**
     * 我的粉丝列表
     */
    @GetMapping("/followers")
    public Result<List<FollowerVO>> getFollowerList() {
        Long currentUserId = getCurrentUserId();
        List<FollowerVO> list = userFollowService.getFollowerList(currentUserId);
        return Result.success(list);
    }

    /**
     * 互相关注列表
     */
    @GetMapping("/mutual")
    public Result<List<FollowingVO>> getMutualFollowList() {
        Long currentUserId = getCurrentUserId();
        List<FollowingVO> list = userFollowService.getMutualFollowList(currentUserId);
        return Result.success(list);
    }

    /**
     * 查询粉丝数量
     */
    @GetMapping("/follower-count")
    public Result<Long> getFollowerCount(@RequestParam Long userId) {
        Long count = userFollowService.getFollowerCount(userId);
        return Result.success(count);
    }

    /**
     * 查询关注数量
     */
    @GetMapping("/following-count")
    public Result<Long> getFollowingCount(@RequestParam Long userId) {
        Long count = userFollowService.getFollowingCount(userId);
        return Result.success(count);
    }

    /**
     * 获取当前登录用户 ID
     */
    private Long getCurrentUserId() {
        if (UserContext.getUser() == null) {
            throw new RuntimeException("当前登录用户信息为空，请重新登录");
        }

        Long userId = UserContext.getUser().getId();

        if (userId == null) {
            throw new RuntimeException("当前登录用户 ID 为空");
        }

        return userId;
    }
}
