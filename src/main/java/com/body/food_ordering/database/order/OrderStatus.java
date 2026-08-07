package com.body.food_ordering.database.order;


import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.result.ResultCode;
import lombok.Getter;
import lombok.Setter;

@Getter
public enum OrderStatus {
    PENDING_PAY(0,"待付款"),
    PENDING_ACCEPTANCE(1,"待接单"),
    PREPARING(2,"备餐中"),
    READY_FOR_PICKUP(3,"待取餐"),
    DELIVERING(4,"派送中"),
    DELIVERED(5,"送达"),
    COMPLETED(6,"完成订单"),
    CANCELLED_BY_CUSTOMER(7,"顾客取消订单"),
    CANCELLED_BY_MERCHANT(8,"商家拒绝接单");


    private Integer code;
    private String msg;

    private OrderStatus(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
    public static OrderStatus getByCode(Integer code) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        throw new BusinessException(ResultCode.ORDER_STATUS_ERROR);
    }
}
