package com.body.food_ordering.mvc.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.body.food_ordering.database.rider.Rider;


public interface RiderMapper extends BaseMapper<Rider> {
    default Rider getRider(String id){
        LambdaQueryWrapper<Rider> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Rider::getRiderId,id);
        return selectOne(queryWrapper);
    }
}
