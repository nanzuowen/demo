package com.example.demo.service;

import com.example.demo.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {
    int save(User user);
    User getById(Long id);
    List<User> getAll();
    User findByUsername(String username);
    int update(User user);
    int deleteById(Long id);
    void registerWithAccount(User user);
}
