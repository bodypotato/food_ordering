package com.body.food_ordering.mvc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.database.user.dto.UpdatePasswordDTO;
import com.body.food_ordering.database.user.dto.UserResponseDTO;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.UserMapper;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PutMapping;

@Service
public class EditMsgService implements IService{
    @Autowired
    UserMapper userMapper;

    @Autowired
    PasswordEncoder passwordEncoder;



    public Boolean updatePassword(String email, UpdatePasswordDTO updatePasswordDTO){
        User user = emailExist(email);
        if(!passwordEncoder.matches(updatePasswordDTO.getOldPassword(),user.getUserPassword())){
            throw new BusinessException(ResultCode.EMAIL_PASSWORD_ERROR);
        }
        user.setUserPassword(passwordEncoder.encode(updatePasswordDTO.getNewPassword()));
        return userMapper.updateById(user)>0;
    }

    @CachePut(value="user",key="#email")
    public UserResponseDTO updateName(String email, String newName){
        User user =  emailExist(email);
        user.setUserName(newName);
        userMapper.updateById(user);
        return UserResponseDTO.toDTO(user);
    }

    public User emailExist(String email){
        User user = userMapper.getUserByEmail(email);
        if(user == null){
            throw new BusinessException(ResultCode.EMAIL_PASSWORD_ERROR);
        }
        return user;
    }
}
