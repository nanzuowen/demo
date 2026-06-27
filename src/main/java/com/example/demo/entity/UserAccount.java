package com.example.demo.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UserAccount {
    private Long id;
    private Long userId;
    private BigDecimal balance;
    private LocalDateTime createTime;
}