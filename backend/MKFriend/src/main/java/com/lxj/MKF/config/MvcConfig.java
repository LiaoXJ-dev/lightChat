package com.lxj.MKF.config;

import com.lxj.MKF.common.intercepter.LoginInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Configuration
@ConditionalOnClass(DispatcherServlet.class)
public class MvcConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    public MvcConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
        System.out.println("===== MvcConfig 已经被 Spring 实例化加载成功 =====");
    }

    // 定义放行路径（根据你自己业务修改）
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/upload/**",
            "/user/user/login",
            "/user/user/regist",
            "/doc.html",
            "/webjars/**",
            "/swagger-resources/**",
            "/v3/api-docs/**",
            "/favicon.ico",
            "/post/**"
    );

    // 没写就是默认拦截任何路径
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
//        System.out.println("===== 开始注册 LoginInterceptor =====");
//        System.out.println("拦截路径：/**");
//        System.out.println("放行路径：" + EXCLUDE_PATHS);

        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(EXCLUDE_PATHS);

//        System.out.println("===== LoginInterceptor 注册完成 =====");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 访问路径
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:///D:/upload/");
    }
}
