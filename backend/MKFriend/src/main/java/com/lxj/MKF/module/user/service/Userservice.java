package com.lxj.MKF.module.user.service;

import com.baomidou.mybatisplus.spring.service.IService;
import com.lxj.MKF.module.user.entity.dto.LoginDto;
import com.lxj.MKF.module.user.entity.dto.RegistDto;
import com.lxj.MKF.module.user.entity.po.User;

public interface Userservice extends IService<User> {

    User login(LoginDto userLoginDTO);

    User getById(Long userId);

    Boolean regist(RegistDto registDto);
}
