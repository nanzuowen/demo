package com.example.demo.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UserSaveDTO {
    @NotBlank(message = "用户名不能为空")
    @Length(min = 2,max = 20,message = "用户名长度必须在2-20之间")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6,max = 20,message = "密码长度必须在6-20之间")
    private String password;

    @NotNull(message = "年龄不能为空")
    @Min(value = 1,message = "年龄必须大于0")
    private Integer age;
}
