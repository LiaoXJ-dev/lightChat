package com.lxj.MKF.module.olineUser.controller;

import com.lxj.MKF.common.result.Result;
import com.lxj.MKF.module.olineUser.config.OnlineUserManager;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/ws")
public class WebScoketController {

    @Resource
    OnlineUserManager onlineUserManager;

    @GetMapping("/online/{userId}")
    public Result<Boolean> isOnline(@PathVariable Long userId) {
        return Result.success(onlineUserManager.isOnline(userId));
    }

}
