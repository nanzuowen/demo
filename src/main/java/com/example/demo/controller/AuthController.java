package com.example.demo.controller;

import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.Result;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody LoginDTO loginDTO) {

        //校验验证码
        String captchaKey = "captcha:" + loginDTO.getPhone();
        String cachedCaptcha = (String)redisTemplate.opsForValue().get(captchaKey);

        if(cachedCaptcha == null){
            return Result.error(400,"验证码已过期，请重新获取");
        }
        if(!cachedCaptcha.equals(loginDTO.getCaptcha())){
            return Result.error(400,"验证码错误");
        }
        redisTemplate.delete(captchaKey);

        // 1. 根据用户名查用户（这里需要你在 UserService 里加一个 findByUsername 方法）
        User user = userService.findByUsername(loginDTO.getUsername());

        // 2. 校验用户是否存在，密码是否正确（实际生产会用加密，这里先明文比对）
        if (user == null || !user.getPassword().equals(loginDTO.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }

        // 3. 生成 Token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername());

        redisTemplate.opsForValue().set("token:" + user.getId(), token, 7, TimeUnit.DAYS);

        // 4. 返回 Token
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.success(data);
    }

    //获取验证码
    @GetMapping("/captcha")
    public Result<String> getCaptcha(@RequestParam String phone){
        //1.生成随机4位数字验证码
        String code = String.format("%04d",new Random().nextInt(9999));
        //2.存入Redis,Key:captcha:phone,过期时间300秒
        redisTemplate.opsForValue().set("captcha:" + phone, code, 300, TimeUnit.SECONDS);
        // 实际生产不会把验证码明文返回，这里为了演示接口联调
        return Result.success("验证码已发送（模拟）: " + code, null);
    }
}