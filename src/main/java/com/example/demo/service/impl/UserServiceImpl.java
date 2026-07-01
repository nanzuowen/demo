package com.example.demo.service.impl;

import com.alibaba.fastjson.JSON;
import com.example.demo.entity.User;
import com.example.demo.entity.UserAccount;
import com.example.demo.mapper.UserAccountMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public int save(User user){
        return userMapper.insert(user);
    }

    public User getById(Long id){
        String cacheKey = "user:" + id;
        //1.查缓存
        String cached = (String) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null){
            System.out.println("🔥 缓存命中！直接从 Redis 返回数据"); // 加这一行
            //判断是否是空值占位符（防缓存穿透）
            if("NULL".equals(cached)) return null;
            return JSON.parseObject(cached,User.class);
        }

        //2.缓存未命中，尝试获取“互斥锁”
        String lockKey = "lock:user:" + id;
        // setIfAbsent 就是 Redis 的 SETNX 命令：如果 key 不存在则设置，返回 true；存在则返回 false
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);

        if (Boolean.TRUE.equals(locked)){
            // 拿到了锁，意味着我是第一个线程，我去查数据库
            try {
                // ★ 双重检查：可能在我获得锁的瞬间，其他线程已经把数据写进缓存了
                String cachedAgain = (String) redisTemplate.opsForValue().get(cacheKey);
                if(cachedAgain != null){
                    if("NULL".equals(cachedAgain)) return null;
                    return JSON.parseObject(cachedAgain,User.class);
                }
                System.out.println("💾 缓存未命中，准备查询数据库"); // 加这一行
                User user = userMapper.selectById(id);
                if(user == null) {
                    // 如果数据库也没有，为了防止恶意攻击一直查库，缓存一个“空值”，60s后过期
                    redisTemplate.opsForValue().set(cacheKey, "NULL", 60, TimeUnit.SECONDS);
                    return null;
                }
                // 生成一个 300~600 秒之间的随机数（5~10分钟）
                int randomTtl = 300 + new Random().nextInt(300);
                // ★ 缓存真实数据，随机过期时间（防雪崩）
                redisTemplate.opsForValue().set(cacheKey,JSON.toJSONString(user),randomTtl, TimeUnit.SECONDS);
                return user;
            }finally {
                //释放锁
                redisTemplate.delete(lockKey);
            }
        }else{
            // 没拿到锁，说明有其他线程正在查数据库，我睡一会儿再试
            try{
                Thread.sleep(50);
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
            //递归调用自己，再次去查缓存
            return getById(id);
        }
    }
    public List<User> getAll(){
        return userMapper.selectAll();
    }

    public User findByUsername(String username){
        return userMapper.selectByUsername(username);
    }

    public int update(User user){
        return userMapper.update(user);
    }
    public int deleteById(Long id){
        return userMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerWithAccount(User user){
        userMapper.insert(user);
        Long userId = user.getId();
        System.out.println("用户插入成功，ID: " + userId);

        UserAccount account = new UserAccount();
        account.setUserId(userId);
        account.setBalance(new BigDecimal("100.00"));

        int result = userAccountMapper.insert(account);
        System.out.println("账户创建成功，余额：100.00");

        if(user.getAge() != null && user.getAge() > 70){
            throw new RuntimeException( "用户年龄超过70岁，风控拦截，触发全部回滚！");
        }
    }
}
