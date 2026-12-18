package com.lxj.MKF.module.user.controller;


import com.lxj.MKF.common.result.Result;
import com.lxj.MKF.config.JwtProperties;
import com.lxj.MKF.module.user.entity.dto.LoginDto;
import com.lxj.MKF.module.user.entity.dto.RegistDto;
import com.lxj.MKF.module.user.entity.po.User;
import com.lxj.MKF.module.user.entity.vo.UserVO;
import com.lxj.MKF.module.user.service.Userservice;
import com.lxj.MKF.util.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/user")
public class Usercontroller {

    @Autowired
    Userservice userservice;
    @Autowired
    private JwtUtil jwtUtil;
//    @Autowired
//    JwtProperties jwtProperties;
    @PostMapping("/login")
    public Result login(@RequestBody LoginDto loginDto){
        User user =  userservice.login(loginDto);
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        String token =  jwtUtil.createToken(user.getId());

        userVO.setToken(token);
        return Result.success(userVO);
    }
    @PostMapping("/regist")
    public Result regist(@RequestBody RegistDto registDto){
        System.out.println(registDto.toString());
      Boolean flag =   userservice.regist(registDto);
        if (flag){
            return Result.success("注册成功");
        }else {
            return Result.success("注册失败");
        }
    }
}
