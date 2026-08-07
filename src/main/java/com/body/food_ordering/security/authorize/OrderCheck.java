package com.body.food_ordering.security.authorize;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.order.Order;
import com.body.food_ordering.database.rider.Rider;
import com.body.food_ordering.database.store.Store;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.OrderMapper;
import com.body.food_ordering.mvc.mapper.RiderMapper;
import com.body.food_ordering.mvc.mapper.StoreMapper;
import com.body.food_ordering.mvc.mapper.UserMapper;
import com.body.food_ordering.result.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class OrderCheck {

    @Autowired
    UserMapper userMapper;
    @Autowired
    StoreMapper storeMapper;
    @Autowired
    RiderMapper riderMapper;
    @Autowired
    OrderMapper orderMapper;

    public Boolean customerCheck(Integer orderId,String email){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getCustomerEmail().equals(email)){
            return false;
        }
        return true;
    }

    public Boolean merchantCheck(Integer orderId,String email){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        User merchant = userMapper.getUserByEmail(email);
        if(merchant == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        Store store = storeMapper.selectById(order.getStoreId());
        if(store == null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        if(!store.getUserId().equals(merchant.getUserId())){
            return false;
        }

        return true;
    }

    public Boolean riderCheck(Integer orderId,String email){
        User userRider = userMapper.getUserByEmail(email);
        if(userRider == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        LambdaQueryWrapper<Rider> riderWrapper = new LambdaQueryWrapper<>();
        riderWrapper.eq(Rider::getUserId, userRider.getUserId());
        Rider rider =  riderMapper.selectOne(riderWrapper);

        if(!order.getRiderId().equals(rider.getRiderId())){
            return false;
        }
        return true;
    }

}
