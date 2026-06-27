package com.example.demo.service.impl;

import com.example.demo.entity.User;
import com.example.demo.entity.UserAccount;
import com.example.demo.mapper.UserAccountMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Override
    public int save(User user){
        return userMapper.insert(user);
    }
    public User getById(Long id){
        return userMapper.selectById(id);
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
