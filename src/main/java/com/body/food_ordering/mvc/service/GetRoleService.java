package com.body.food_ordering.mvc.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.rider.Rider;
import com.body.food_ordering.database.store.Store;
import com.body.food_ordering.database.store.dto.StoreMsgDTO;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.RiderMapper;
import com.body.food_ordering.mvc.mapper.StoreMapper;
import com.body.food_ordering.mvc.mapper.UserMapper;
import com.body.food_ordering.result.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GetRoleService implements IService{
    @Autowired
    UserMapper userMapper;
    @Autowired
    StoreMapper storeMapper;
    @Autowired
    RiderMapper riderMapper;
    public Boolean toBeMerchant(String email, StoreMsgDTO storeMsg){
        //判断store是否存在
        Store storeDB = storeMapper.getStore(storeMsg.getStoreName(),storeMsg.getStoreAddress());
        if(storeDB != null){
            throw new BusinessException(ResultCode.STORE_CONFLICT);
        }
        Store store = storeMsg.toStore();
        //查询用户
        User user = userMapper.getUserByEmail(email);
        if(user==null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setUserRole("merchant");
        if(userMapper.updateById(user)==0){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        store.setUserId(user.getUserId());

        if(storeMapper.insert(store)==0){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return true;
    }

    public Boolean toBeRider(String email){
        User user = userMapper.getUserByEmail(email);
        if(user==null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setUserRole("rider");
        if(userMapper.updateById(user)==0){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        //查询user是否已经注册
        LambdaQueryWrapper<Rider> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Rider::getUserId,user.getUserId());
        if(riderMapper.selectOne(queryWrapper)!=null){
            throw new BusinessException(ResultCode.RIDER_CONFLICT);
        }

        Rider rider = new Rider();
        rider.setUserId(user.getUserId());
        if(riderMapper.insert(rider)==0){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return true;
    }
}
