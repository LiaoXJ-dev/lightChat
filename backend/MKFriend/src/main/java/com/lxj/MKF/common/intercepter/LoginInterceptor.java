package com.lxj.MKF.common.intercepter;

import com.lxj.MKF.common.context.UserContext;
import com.lxj.MKF.module.user.entity.po.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();
//
//        System.out.println("========== LoginInterceptor 开始拦截 ==========");
//        System.out.println("请求方式：" + method);
//        System.out.println("请求地址：" + requestURI);

        String token = request.getHeader("Authorization");

        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token == null || token.isBlank()) {
//            System.out.println("拦截原因：未携带 Authorization token");
//            System.out.println("========== LoginInterceptor 拦截结束 ==========");

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录\"}");
            return false;
        }

        // TokenAuthenticationFilter 已经完成 JWT 校验并保存用户
        User currentUser = UserContext.getUser();

        if (currentUser == null || currentUser.getId() == null) {
//            System.out.println("拦截原因：用户上下文为空，可能是 token 解析失败");
//            System.out.println("========== LoginInterceptor 拦截结束 ==========");

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"登录信息异常\"}");
            return false;
        }
//
//        System.out.println("登录拦截器获取当前用户ID：" + currentUser.getId());
//        System.out.println("========== LoginInterceptor 放行 ==========");

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request,
                           HttpServletResponse response,
                           Object handler,
                           ModelAndView modelAndView) throws Exception {
        // 不需要处理
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) throws Exception {
        UserContext.remove();

        if (ex != null) {
            System.out.println("LoginInterceptor 请求完成，发生异常：" + ex.getMessage());
        } else {
            System.out.println("LoginInterceptor 请求完成，已清理 UserContext");
        }
    }
}
