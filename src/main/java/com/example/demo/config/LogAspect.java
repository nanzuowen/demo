package com.example.demo.config;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
public class LogAspect {

    @Autowired
    private StringRedisTemplate stringRedisTemplate; // 用 StringRedisTemplate 更方便

    // 1. 定义切点：拦截 controller 包下的所有方法
    @Pointcut("execution(* com.example.demo.controller.*.*(..))")
    public void controllerMethod() {}

    // 2. 环绕通知（既可以执行前置逻辑，也可以控制是否执行目标方法）
    @Around("controllerMethod()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // --- 前置逻辑：限流（开始） ---
        // 获取当前请求的 IP
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String ip = "unknown";
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            ip = request.getRemoteAddr();
        }

        // Redis 限流 Key
        String rateKey = "rate_limit:" + ip;
        // 计数 +1
        Long count = stringRedisTemplate.opsForValue().increment(rateKey);
        // 如果是第一次访问，设置过期时间为 60 秒
        if (count != null && count == 1) {
            stringRedisTemplate.expire(rateKey, 60, TimeUnit.SECONDS);
        }

        // 如果超过 10 次，直接抛出异常（全局异常处理器会捕获并返回友好提示）
        if (count != null && count > 10) {
            throw new RuntimeException("请求过于频繁，请稍后再试");
        }

        // --- 原有的打印日志（保留） ---
        System.out.println("🛑 AOP 拦截到了： " + joinPoint.getSignature().getName() + " 方法即将执行！");

        // --- 执行目标方法（放行） ---
        return joinPoint.proceed();
    }
}