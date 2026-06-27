package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.dto.UserSaveDTO;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @PostMapping
    public Result<String> add(@RequestBody @Valid UserSaveDTO userSaveDTO){
        User user = new User();
        user.setUsername(userSaveDTO.getUsername());
        user.setPassword(userSaveDTO.getPassword());
        user.setAge(userSaveDTO.getAge());
        int result = userService.save(user);
        if(result > 0){
            return Result.success("添加成功",null);
        }
        return Result.error("添加失败");
    }

    @GetMapping("/{id}")
    public Result<User> get(@PathVariable Long id){
        User user = userService.getById(id);
        if(user != null){
            return Result.success(user);
        }
        return  Result.error("用户不存在");
    }

    @GetMapping
    public Result<List<User>> list(){
        List<User> list = userService.getAll();
        return Result.success(list);
    }

    @PutMapping
    public Result<String> update(User user){
        int result = userService.update(user);
        if(result>0){
            return Result.success("更新成功",null);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(Long id){
        int result = userService.deleteById(id);
        if(result>0){
            return Result.success("删除成功",null);
        }
        return  Result.error("删除失败");
    }

    @PostMapping("/register-account")
    public Result<String> registerWithAccount(@RequestBody @Valid UserSaveDTO userSaveDTO){
        // 将 DTO 转为 Entity
        User user = new User();
        user.setUsername(userSaveDTO.getUsername());
        user.setPassword(userSaveDTO.getPassword());
        user.setAge(userSaveDTO.getAge());

        userService.registerWithAccount(user);
        return Result.success("注册成功，并自动创建账户",null);
    }
}
