package com.lxj.MKF.module.user.entity.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FriendVO {

    /**
     * 好友关系记录 ID
     */
    private Long id;

    /**
     * 好友用户 ID
     */
    private Long friendId;

    /**
     * 备注名
     */
    private String remark;

    /**
     * 来源：1 手机号，2 扫码，3 搜索等
     */
    private Integer source;

    /**
     * 状态：1 正常，0 删除/拉黑
     */
    private Integer status;

    /**
     * 建立好友关系时间
     */
    private LocalDateTime createdAt;

    /**
     * 好友昵称
     */
    private String username;

    /**
     * 好友头像
     */
    private String image;

    /**
     * 好友手机号
     */
    private String phone;
}
