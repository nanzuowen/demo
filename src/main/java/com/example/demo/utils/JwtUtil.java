package com.example.demo.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

public class JwtUtil {

    // 1. 密钥（实际项目中放在配置文件里，这里为了演示写死，长度必须大于32位）
    private static final String SECRET = "your-very-long-secret-key-for-jwt-which-must-be-32-bytes";
    // 2. 过期时间（毫秒），这里设 7 天
    private static final long EXPIRATION = 7 * 24 * 60 * 60 * 1000L;

    // 生成 Token
    public static String generateToken(Long userId, String username) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(username)                  // 用户名
                .claim("userId", userId)            // 自定义用户ID
                .issuedAt(new Date())               // 签发时间
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION)) // 过期时间
                .signWith(key)                      // 签名
                .compact();
    }

    // 解析 Token（校验合法性，返回 Claims）
    public static Claims parseToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
