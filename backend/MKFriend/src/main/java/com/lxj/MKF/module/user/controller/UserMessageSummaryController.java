package com.lxj.MKF.module.user.controller;

import com.lxj.MKF.common.context.UserContext;
import com.lxj.MKF.common.result.Result;

import com.lxj.MKF.module.user.entity.po.UserMessageSummary;
import com.lxj.MKF.module.user.service.UserMessageSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/message-summary")
public class UserMessageSummaryController {

    @Autowired
    private UserMessageSummaryService userMessageSummaryService;

    /**
     * 查询当前登录用户的消息汇总
     */
    @GetMapping("/current")
    public Result<UserMessageSummary> current() {
        Long userId = UserContext.getUser().getId();
        UserMessageSummary summary = userMessageSummaryService.initSummary(userId);
        return Result.success(summary);
    }

    /**
     * 根据用户 ID 查询消息汇总
     */
    @GetMapping("/{userId}")
    public Result<UserMessageSummary> getByUserId(@PathVariable Long userId) {
        UserMessageSummary summary = userMessageSummaryService.getByUserId(userId);
        return Result.success(summary);
    }

    /**
     * 新增消息汇总
     */
    @PostMapping
    public Result<Boolean> add(@RequestBody UserMessageSummary summary) {
        return Result.success(userMessageSummaryService.addSummary(summary));
    }

    /**
     * 修改消息汇总
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody UserMessageSummary summary) {
        return Result.success(userMessageSummaryService.updateSummary(summary));
    }

    /**
     * 根据 ID 删除
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        return Result.success(userMessageSummaryService.deleteById(id));
    }

    /**
     * 根据用户 ID 删除
     */
    @DeleteMapping("/user/{userId}")
    public Result<Boolean> deleteByUserId(@PathVariable Long userId) {
        return Result.success(userMessageSummaryService.deleteByUserId(userId));
    }

    /**
     * 增加消息数量
     *
     * 参数示例：
     * type = COMMENT / LIKE / FOLLOW / MESSAGE / FRIEND_APPLY
     * count = 1
     */
    @PostMapping("/increase")
    public Result<Void> increase(
            @RequestParam String type,
            @RequestParam(defaultValue = "1") Integer count
    ) {
        Long userId = UserContext.getUser().getId();
        userMessageSummaryService.increaseCount(userId, type, count);
        return Result.success();
    }

    /**
     * 减少消息数量
     */
    @PostMapping("/decrease")
    public Result<Void> decrease(
            @RequestParam String type,
            @RequestParam(defaultValue = "1") Integer count
    ) {
        Long userId = UserContext.getUser().getId();
        userMessageSummaryService.decreaseCount(userId, type, count);
        return Result.success();
    }
}
