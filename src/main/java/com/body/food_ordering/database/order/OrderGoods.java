package com.body.food_ordering.database.order;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("order_goods")
public class OrderGoods {
    private Integer orderId;
    private Integer goodsId;
    private BigDecimal goodsPrice;
    private Integer goodsQuantity;
    public static OrderGoods toOrderGoods(Integer orderId,Integer goodsId,BigDecimal goodsPrice,Integer goodsQuantity) {
        OrderGoods orderGoods = new OrderGoods();
        orderGoods.setOrderId(orderId);
        orderGoods.setGoodsId(goodsId);
        orderGoods.setGoodsQuantity(goodsQuantity);
        orderGoods.setGoodsPrice(goodsPrice);
        return orderGoods;
    }
}
