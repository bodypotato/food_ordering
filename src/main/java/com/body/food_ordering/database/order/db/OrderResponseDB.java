package com.body.food_ordering.database.order.db;

import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import com.body.food_ordering.database.order.OrderStatus;
import com.body.food_ordering.database.order.dto.OrderItemsResponse;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.rider.dto.RiderResponseDTO;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponseDB {
    Integer orderId;

    Integer riderId;
    String riderName;

    BigDecimal orderSumPrice;
    BigDecimal riderServiceFee;

    LocalDateTime  createTime;
    LocalDateTime deliveredTime;
    LocalDateTime completeTime;

    String deliverAddress;

    Integer status;
    
    public OrderResponseDTO toDTO(List<OrderItemsResponse> orderItemsResponseList) {
        RiderResponseDTO riderResponseDTO = new RiderResponseDTO(this.riderId,this.riderName);

        OrderResponseDTO orderResponseDTO = new OrderResponseDTO();
        orderResponseDTO.setOrderId(orderId);
        orderResponseDTO.setGoodsMsg(orderItemsResponseList);
        orderResponseDTO.setRiderMsg(riderResponseDTO);
        orderResponseDTO.setOrderSumPrice(orderSumPrice);
        orderResponseDTO.setRiderServiceFee(riderServiceFee);
        orderResponseDTO.setCreateTime(createTime);
        orderResponseDTO.setDeliveredTime(deliveredTime);
        orderResponseDTO.setCompleteTime(completeTime);
        orderResponseDTO.setDeliverAddress(deliverAddress);
        orderResponseDTO.setStatus(OrderStatus.getByCode(status));

        return orderResponseDTO;
    }
}
