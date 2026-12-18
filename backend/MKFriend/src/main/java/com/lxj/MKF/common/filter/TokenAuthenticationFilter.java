package com.lxj.MKF.common.filter;

import com.lxj.MKF.common.context.UserContext;
import com.lxj.MKF.module.user.entity.po.User;
import com.lxj.MKF.module.user.service.Userservice;
import com.lxj.MKF.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private Userservice userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String requestURI = request.getRequestURI();
        String method = request.getMethod();

//        System.out.println("========== TokenAuthenticationFilter 开始 ==========");
//        System.out.println("请求方式：" + method);
//        System.out.println("请求地址：" + requestURI);

        String token = request.getHeader("Authorization");

        // 兼容前端传 "Bearer xxx" 的情况
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token == null || token.isBlank()) {
//            System.out.println("未携带 Authorization token，交给后续 Security 处理");
//            System.out.println("========== TokenAuthenticationFilter 结束 ==========");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 校验 JWT 是否合法、是否过期
            if (!jwtUtil.validateToken(token)) {
//                System.out.println("JWT 校验失败，token 无效或已过期");
//                System.out.println("========== TokenAuthenticationFilter 结束 ==========");
                filterChain.doFilter(request, response);
                return;
            }

            // 从 JWT 中解析 userId
            Long userId = jwtUtil.getUserIdByToken(token);
            System.out.println("JWT 解析到 userId：" + userId);

            if (userId == null) {
//                System.out.println("JWT 中未获取到 userId");
//                System.out.println("========== TokenAuthenticationFilter 结束 ==========");
                filterChain.doFilter(request, response);
                return;
            }

            User user = userService.getById(userId);

            if (user == null) {
//                System.out.println("用户不存在，userId：" + userId);
//                System.out.println("========== TokenAuthenticationFilter 结束 ==========");
                filterChain.doFilter(request, response);
                return;
            }

            if (user.getStatus() != null && user.getStatus() == 0) {
//                System.out.println("账号已禁用，userId：" + userId);
//                System.out.println("========== TokenAuthenticationFilter 结束 ==========");
                filterChain.doFilter(request, response);
                return;
            }

            // 存入项目自己的 UserContext
            UserContext.saveUser(user);

            // 告诉 Spring Security 当前请求已经认证
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(
                            user.getId(),
                            null,
                            Collections.emptyList()
                    );

            SecurityContextHolder.getContext().setAuthentication(authenticationToken);

//            System.out.println("Token 认证成功，当前用户 ID：" + user.getId());

        } catch (Exception e) {
//            System.out.println("Token 认证过程发生异常：" + e.getMessage());
            e.printStackTrace();
            SecurityContextHolder.clearContext();
        }

        try {
            // 继续执行后续过滤器、拦截器和 Controller
            filterChain.doFilter(request, response);
        } finally {
            // 请求处理完成后清理 ThreadLocal，防止线程池复用导致用户信息串号
            UserContext.remove();

            // 清理 Spring Security 上下文
            SecurityContextHolder.clearContext();

//            System.out.println("TokenAuthenticationFilter 已清理 UserContext 和 SecurityContext");
        }

//        System.out.println("========== TokenAuthenticationFilter 结束 ==========");
    }
}
