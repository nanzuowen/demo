package com.example.demo.controller;

import com.example.demo.dto.Result;
import com.example.demo.dto.UserSaveDTO;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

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
    public Result<String> update(@RequestBody User user, HttpServletRequest request){
        // 1. ★ 从请求属性中获取当前登录用户的 ID（由 JwtInterceptor 存入）
        Long currentUserId = Long.valueOf(request.getAttribute("userId").toString());
        // 2. ★ 强制将当前登录用户的 ID 赋给要更新的对象（完全忽略前端传来的 id）
        user.setId(currentUserId);
        int result = userService.update(user);
        if(result>0){
            redisTemplate.delete("user:"+ user.getId());
            return Result.success("更新成功",null);
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id){
        int result = userService.deleteById(id);
        if(result>0){
            redisTemplate.delete("user:"+id);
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

    //给用户加分（模拟打赏，签到等行为）
    @PostMapping("/score/add")
    public Result<String> addScore(@RequestParam Long userId,@RequestParam Integer score){
        // ZSet 的 incrementScore:如果key不存在则自动创建，分数累加
        redisTemplate.opsForZSet().incrementScore("ranking:score",userId.toString(),score);
        return Result.success("加分成功",null);
    }

    //获取积分Top10排行榜（从高到低）
    @GetMapping("/ranking/top")
    public Result<Set<String>> getTop10(){
        //reverseRange : 按分数从高到低排序
        Set<String> top = stringRedisTemplate.opsForZSet().reverseRange("ranking:score",0,9);
        return Result.success(top);
    }
}
