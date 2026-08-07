package com.body.food_ordering.database.store;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("store")
public class Store {
    @TableId(type = IdType.AUTO)
    private Integer storeId;
    private String storeName;
    private String storeAddress;
    private Integer userId;
}