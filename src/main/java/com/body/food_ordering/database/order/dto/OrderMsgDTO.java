package com.body.food_ordering.database.order.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

import java.util.List;

@Data
public class OrderMsgDTO {

    @NotNull
    String deliverAddress;

    @NotEmpty
    List<OrderItems> goodsMsg;

    @NotNull
    @Valid
    Integer storeId;

}
