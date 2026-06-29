package com.example.demo.dto;

import lombok.Data;

@Data
public class LoginDTO {
    private String username;
    private String password;
    private String phone;       //用于获取Redis中存储的验证码
    private String captcha;     //用户输入的验证码
}