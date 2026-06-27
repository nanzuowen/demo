package com.example.demo.config;

import com.example.demo.dto.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j  // 用于打印日志
@RestControllerAdvice   //统一拦截所有Controller的异常
public class GlobalExceptionHandler {

    //处理参数校验失败异常（@Valid 校验不通过时抛出）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> handleValidationException(MethodArgumentNotValidException e){
        // 获取所有信息，拼接成一条字符串
        String errorMsg = e.getBindingResult().getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败：{}",errorMsg);
        return Result.error(400,errorMsg);
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<String> handleRuntimeException(RuntimeException e) {
        // ★ 加这一行，重启后只要触发异常，控制台必定打印这句话 ★
        System.out.println("====== 全局异常处理器已成功拦截 RuntimeException ======");
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(400, e.getMessage());
    }

    //处理其他所有未捕获的异常
    public Result<String> handleException(Exception e){
        log.error("系统异常,e");
        return Result.error("系统繁忙，请稍后再试");
    }
}
