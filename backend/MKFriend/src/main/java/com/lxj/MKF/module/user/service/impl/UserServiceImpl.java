package com.lxj.MKF.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.lxj.MKF.module.user.entity.dto.LoginDto;
import com.lxj.MKF.module.user.entity.dto.RegistDto;
import com.lxj.MKF.module.user.entity.po.User;
import com.lxj.MKF.module.user.mapper.UserMapper;
import com.lxj.MKF.module.user.service.Userservice;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements Userservice {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User login(LoginDto userLoginDTO) {

        System.out.println("我的用户信息"+userLoginDTO);
        User user = userMapper.getUserByname(userLoginDTO.getUsername());
        if (user == null) {
            throw new RuntimeException("没有该用户");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        boolean passwordOk = passwordEncoder.matches(userLoginDTO.getPassword(), user.getPassword());
        if (!passwordOk) {
            throw new RuntimeException("密码错误");
        }
        userMapper.updateById(user);
        return user;
    }

    @Override
    public User getById(Long userId) {
        return super.getById(userId);
    }

    @Override
    public Boolean regist(RegistDto dto) {
        // 基础判空
        if (!StringUtils.hasText(dto.getUserName())
                || !StringUtils.hasText(dto.getPassword())
                || !StringUtils.hasText(dto.getPhone())) {
            throw new RuntimeException("用户名、密码、手机号不能为空");
        }

        // 校验两次密码一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new RuntimeException("两次输入密码不一致");
        }

        // 校验用户名是否已存在
        QueryWrapper<User> nameWrapper = new QueryWrapper<>();
        nameWrapper.eq("username", dto.getUserName());
        Long nameCount = userMapper.selectCount(nameWrapper);
        if (nameCount > 0) {
            throw new RuntimeException("该用户名已被注册");
        }

        // 校验手机号是否已存在
        QueryWrapper<User> phoneWrapper = new QueryWrapper<>();
        phoneWrapper.eq("phone", dto.getPhone());
        Long phoneCount = userMapper.selectCount(phoneWrapper);
        if (phoneCount > 0) {
            throw new RuntimeException("该手机号已注册");
        }

        // 组装用户实体
        User newUser = User.builder()
                .username(dto.getUserName())
                .phone(dto.getPhone())
                .image(dto.getAvatarUrl())
                .password(passwordEncoder.encode(dto.getPassword()))
                .status(1)
                .permission(0)
                .money(BigDecimal.ZERO)
                .follow(0)
                .follower(0)
                .openid(null)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // 插入，失败抛异常
        int insert = userMapper.insert(newUser);
        if (insert < 1) {
            throw new RuntimeException("注册失败，数据库写入异常");
        }
        return true;
    }

}
