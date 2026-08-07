package com.body.food_ordering.database.order;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;


import com.body.food_ordering.database.user.User;
import com.body.food_ordering.security.principal.MyPrincipal;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order{
    @TableId(type = IdType.AUTO)
    Integer orderId;
    String customerEmail;
    String userPhone;
    Integer riderId;
    Integer storeId;
    String deliverAddress;
    BigDecimal orderSumPrice;
    BigDecimal riderServiceFee;
    Integer status=0;

    LocalDateTime createTime;
    LocalDateTime deliveredTime;
    LocalDateTime completeTime;

    public Order(){}

    public Order(User user,Integer storeId,String deliverAddress,BigDecimal orderSumPrice) {
        this.customerEmail = user.getUserEmail();
        this.userPhone = user.getUserPhone();
        this.storeId = storeId;
        this.deliverAddress = deliverAddress;
        this.orderSumPrice = orderSumPrice;
        this.createTime = LocalDateTime.now();
        riderServiceFee = orderSumPrice.divide(new BigDecimal("10"),2, RoundingMode.HALF_UP);
    }
}
