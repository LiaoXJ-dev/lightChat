package com.lxj.MKF.module.user.controller;

import com.lxj.MKF.common.context.UserContext;
import com.lxj.MKF.module.user.entity.vo.FriendVO;
import com.lxj.MKF.module.user.service.UserFriendService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user/friend")
public class UserFriendController {

    @Resource
    private UserFriendService userFriendService;

    /**
     * 获取当前登录用户的好友列表
     * GET /user/friend/list
     */
    @GetMapping("/list")
    public List<FriendVO> list() {
        Long userId = getCurrentUserId();
        return userFriendService.getFriendList(userId);
    }

    /**
     * 查询当前登录用户的某个好友信息
     * GET /user/friend/detail?friendId=1
     */
    @GetMapping("/detail")
    public FriendVO detail(@RequestParam Long friendId) {
        Long userId = getCurrentUserId();
        return userFriendService.getFriendDetail(userId, friendId);
    }

    /**
     * 添加好友
     * POST /user/friend/add
     * body: { "friendId": 1, "source": 1 }
     * userId 从 token / UserContext 获取，前端不用传
     */
    @PostMapping("/add")
    public String add(@RequestBody AddFriendDTO dto) {
        Long userId = getCurrentUserId();
        userFriendService.addFriend(userId, dto.getFriendId(), dto.getSource());
        return "添加成功";
    }

    /**
     * 删除好友
     * POST /user/friend/remove
     * body: { "friendId": 1 }
     * userId 从 token / UserContext 获取
     */
    @PostMapping("/remove")
    public String remove(@RequestBody AddFriendDTO dto) {
        Long userId = getCurrentUserId();
        userFriendService.removeFriend(userId, dto.getFriendId());
        return "删除成功";
    }

    /**
     * 判断当前登录用户和目标用户是否为好友
     * GET /user/friend/check?friendId=1
     */
    @GetMapping("/check")
    public Boolean check(@RequestParam Long friendId) {
        Long userId = getCurrentUserId();
        return userFriendService.isFriend(userId, friendId);
    }

    /**
     * 从 UserContext 获取当前登录用户 ID
     */
    private Long getCurrentUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new RuntimeException("未获取到登录用户信息，请重新登录");
        }
        return userId;
    }

    /**
     * 添加/删除好友请求参数
     * 注意：userId 不再由前端传入，由后端从 UserContext 获取
     */
    @lombok.Data
    public static class AddFriendDTO {

        /**
         * 好友用户 ID
         */
        private Long friendId;

        /**
         * 来源：1 手机号，2 扫码，3 搜索等
         */
        private Integer source;
    }
}
