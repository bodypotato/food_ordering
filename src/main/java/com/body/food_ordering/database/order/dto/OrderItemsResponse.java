package com.body.food_ordering.database.order.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemsResponse {
    private String goodsName;
    private BigDecimal goodsPrice;
    private Integer goodsQuantity;


    private String storeName;

}
