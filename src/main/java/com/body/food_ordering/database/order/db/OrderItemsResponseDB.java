package com.body.food_ordering.database.order.db;

import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import com.body.food_ordering.database.order.dto.OrderItemsResponse;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemsResponseDB {
    private String goodsName;
    private BigDecimal goodsPrice;
    private Integer goodsQuantity;
    private String storeName;
    private Integer orderId;

    public OrderItemsResponse toDTO(){
        OrderItemsResponse orderItemsResponse = new OrderItemsResponse();
        orderItemsResponse.setGoodsName(goodsName);
        orderItemsResponse.setGoodsPrice(goodsPrice);
        orderItemsResponse.setGoodsQuantity(goodsQuantity);
        orderItemsResponse.setStoreName(storeName);

        return orderItemsResponse;
    }
}
