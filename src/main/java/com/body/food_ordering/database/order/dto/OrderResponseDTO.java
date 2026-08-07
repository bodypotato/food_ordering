package com.body.food_ordering.database.order.dto;

import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import com.body.food_ordering.database.order.OrderStatus;
import com.body.food_ordering.database.rider.dto.RiderResponseDTO;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponseDTO {
    Integer orderId;

    List<OrderItemsResponse> goodsMsg;

    RiderResponseDTO riderMsg;

    BigDecimal orderSumPrice;
    BigDecimal riderServiceFee;

    LocalDateTime createTime;
    LocalDateTime deliveredTime;
    LocalDateTime completeTime;

    String deliverAddress;

    OrderStatus status;

}
