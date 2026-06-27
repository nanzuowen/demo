package com.example.demo.mapper;

import com.example.demo.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO user(username,password,email,age,create_time) VALUES(#{username},#{password},#{email},#{age},now())")
    @Options(useGeneratedKeys = true,keyProperty = "id")
    int insert(User user);

    @Select("SELECT * FROM user where id = #{id}")
    User selectById(Long id);

    @Select("select * from user")
    List<User> selectAll();

    @Select("select * from user where username=#{username}")
    User selectByUsername(String username);

    @Update("update user set username=#{username},password=#{password},email=#{email},age=#{age} where id=#{id}")
    int update(User user);

    @Delete("delete from user where id=#{id}")
    int deleteById(Long id);
}
