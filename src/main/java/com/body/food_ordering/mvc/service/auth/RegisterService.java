package com.body.food_ordering.mvc.service.auth;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.database.user.dto.UserRegisterDTO;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.UserMapper;
import com.body.food_ordering.mvc.service.IService;
import com.body.food_ordering.result.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegisterService implements IService {
    @Autowired
    UserMapper userMapper;
    @Autowired
    PasswordEncoder passwordEncoder;
    public Boolean create(UserRegisterDTO userRegisterDTO) {
        User user = userRegisterDTO.toUser();
        user.passwordEncoding(this.passwordEncoder);
        if(emailExists(user)){
            throw new BusinessException(ResultCode.EMAIL_CONFLICT);
        }

        return userMapper.insert(user)>0;
    }

    public Boolean emailExists(User user) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper();
        wrapper.eq(User::getUserEmail, user.getUserEmail());

        return userMapper.selectOne(wrapper) != null;
    }
}
