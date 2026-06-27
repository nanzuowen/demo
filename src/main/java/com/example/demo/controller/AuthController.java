package com.example.demo.controller;

import com.example.demo.dto.LoginDTO;
import com.example.demo.dto.Result;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody LoginDTO loginDTO) {
        // 1. 根据用户名查用户（这里需要你在 UserService 里加一个 findByUsername 方法）
        User user = userService.findByUsername(loginDTO.getUsername());

        // 2. 校验用户是否存在，密码是否正确（实际生产会用加密，这里先明文比对）
        if (user == null || !user.getPassword().equals(loginDTO.getPassword())) {
            return Result.error(401, "用户名或密码错误");
        }

        // 3. 生成 Token
        String token = JwtUtil.generateToken(user.getId(), user.getUsername());

        // 4. 返回 Token
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.success(data);
    }
}