package com.lxj.MKF.module.user.entity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户返回VO（给前端展示，剔除敏感字段 password）
 */
@Data
public class UserVO {

    /**
     * 主键id
     */
    private Long id;

    /**
     * username 用户名（你表里面的 username，对应你之前页面的昵称）
     */
    private String username;

    /**
     * openid 微信openid
     */
    private String openid;

    /**
     * 手机号
     */
    private String phone;

    /**
     * image 头像地址
     */
    private String image;

    /**
     * 余额 money
     */
    private Integer money;

    /**
     * 关注数量 follow
     */
    private Integer follow;

    /**
     * 粉丝数量 follower
     */
    private Integer follower;

    /**
     * 权限标识 permission
     */
    private String permission;

    /**
     * 状态 0禁用 1正常
     */
    private Integer status;

    /**
     * 创建时间 created_at
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间 updated_at
     */
    private LocalDateTime updatedAt;


    private String token;
}
