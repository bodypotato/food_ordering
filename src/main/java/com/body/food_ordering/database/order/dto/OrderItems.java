package com.body.food_ordering.database.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderItems {
    @NotNull
    private Integer goodsId;

    @NotBlank
    private Integer goodsQuantity;

}
