package com.example.demo.mapper;

import com.example.demo.entity.UserAccount;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserAccountMapper {

    @Insert("INSERT INTO user_account(user_id, balance,create_time) VALUES(#{userId}, #{balance}, now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccount account);
}