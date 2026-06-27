package com.example.demo.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LogAspect {

    // 定义规则：在 com.example.demo.controller 包下的所有方法执行前，都自动执行下面的代码
    @Before("execution(* com.example.demo.controller.*.*(..))")
    public void doBefore(JoinPoint joinPoint) {
        System.out.println("🛑 AOP 拦截到了： " + joinPoint.getSignature().getName() + " 方法即将执行！");
    }
}