package com.lxj.MKF.module.user.service;


import com.baomidou.mybatisplus.spring.service.IService;
import com.lxj.MKF.module.user.entity.po.UserMessageSummary;

public interface UserMessageSummaryService
        extends IService<UserMessageSummary> {

    /**
     * 根据用户 ID 查询消息汇总
     */
    UserMessageSummary getByUserId(Long userId);

    /**
     * 初始化用户消息汇总数据
     */
    UserMessageSummary initSummary(Long userId);

    /**
     * 新增汇总记录
     */
    boolean addSummary(UserMessageSummary summary);

    /**
     * 根据 ID 修改汇总记录
     */
    boolean updateSummary(UserMessageSummary summary);

    /**
     * 根据 ID 删除汇总记录
     */
    boolean deleteById(Long id);

    /**
     * 根据用户 ID 删除汇总记录
     */
    boolean deleteByUserId(Long userId);

    /**
     * 增加指定类型的消息数量
     *
     * @param userId 用户 ID
     * @param type   消息类型：COMMENT、LIKE、FOLLOW、MESSAGE、FRIEND_APPLY
     * @param count  增加数量，一般传 1
     */
    void increaseCount(Long userId, String type, Integer count);

    /**
     * 减少指定类型的消息数量
     *
     * @param userId 用户 ID
     * @param type   消息类型
     * @param count  减少数量，一般传 1
     */
    void decreaseCount(Long userId, String type, Integer count);
}
