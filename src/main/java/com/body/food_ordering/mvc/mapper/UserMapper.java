package com.body.food_ordering.mvc.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.body.food_ordering.database.user.User;

public interface UserMapper extends BaseMapper<User> {
    default User getUserByEmail(String email){
        return selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUserEmail, email)
        );
    }
}
