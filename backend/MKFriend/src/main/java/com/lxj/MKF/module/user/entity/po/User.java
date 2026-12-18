package com.lxj.MKF.module.user.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("user")
public class User {

    /**
     * 用户ID 主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 密码哈希
     */
    private String password;

    /**
     * 用户名
     */
    private String username;

    /**
     * 微信 openid
     */
    private String openid;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 头像地址（对应数据库 image）
     */
    private String image;

    /**
     * 余额
     */
    private BigDecimal money;

    /**
     * 发帖数量
     */
    private Integer postCount;


    /**
     * 关注人数
     */
    private Integer follow;

    /**
     * 粉丝人数
     */
    private Integer follower;

    /**
     * 权限：0普通用户 1会员 2超级会员
     */
    private Integer permission;

    /**
     * 状态：0禁用，1正常
     */
    private Integer status;

    /**
     * 注册时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

}
