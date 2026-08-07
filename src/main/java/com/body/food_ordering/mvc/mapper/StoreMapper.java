package com.body.food_ordering.mvc.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.body.food_ordering.database.Permission;
import com.body.food_ordering.database.store.Store;

public interface StoreMapper extends BaseMapper<Store> {
    default Store getStore(String name,String address){
        LambdaQueryWrapper<Store> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Store::getStoreName,name)
                .eq(Store::getStoreAddress,address);
        return selectOne(queryWrapper);
    }
}
