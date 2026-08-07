package com.body.food_ordering.mvc.service.rider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.rider.Rider;
import com.body.food_ordering.database.rider.dto.RiderResponseDTO;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.RiderMapper;
import com.body.food_ordering.mvc.mapper.UserMapper;
import com.body.food_ordering.mvc.service.IService;
import com.body.food_ordering.mvc.service.OrderService;
import com.body.food_ordering.result.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RiderService implements IService {
    @Autowired
    private OrderService orderService;

    @Autowired
    private RiderMapper riderMapper;
    @Autowired
    private UserMapper userMapper;

    public RiderResponseDTO getOwnMsg(String email) {
        User user = userMapper.getUserByEmail(email);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getUserId,user.getUserId());
        Rider rider = riderMapper.selectOne(wrapper);
        return RiderResponseDTO.toDTO(rider.getRiderId(),user.getUserName());
    }

    public List<OrderResponseDTO> getAllOrders(String userEmail){
        User user = userMapper.getUserByEmail(userEmail);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Rider::getUserId,user.getUserId());
        Rider rider = riderMapper.selectOne(wrapper);

        return orderService.getRiderAllOrders(rider.getRiderId());
    }

    public List<OrderResponseDTO> getWaitingPickOrders(){
        return orderService.getWaitingPickOrders();
    }

    public Boolean acceptOrder(Integer orderId,String userEmail){
        return orderService.riderAcceptOrder(orderId,userEmail);
    }

    public Boolean completeOrder(Integer orderId){
        return orderService.riderCompleteOrder(orderId);
    }
}
