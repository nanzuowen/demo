package com.example.demo.config;

import com.example.demo.dto.Result;
import com.example.demo.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 从请求头中获取 Authorization
        String authHeader = request.getHeader("Authorization");

        // 2. 判断是否存在且以 Bearer 开头
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            Result<String> result = Result.error(401, "未登录或 Token 格式错误");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }

        // 3. 提取 Token（去掉 "Bearer " 前缀）
        String token = authHeader.substring(7);

        try {
            // 4. 解析 Token（如果过期或签名错误，这里会抛异常）
            Claims claims = JwtUtil.parseToken(token);
            // 如果想把用户信息传递给 Controller，可以存到 request 属性中
            request.setAttribute("userId", claims.get("userId"));
            request.setAttribute("username", claims.getSubject());
            return true; // 放行
        } catch (Exception e) {
            // 5. 解析失败（Token 过期、伪造等）
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            Result<String> result = Result.error(401, "Token 无效或已过期，请重新登录");
            response.getWriter().write(new ObjectMapper().writeValueAsString(result));
            return false;
        }
    }
}