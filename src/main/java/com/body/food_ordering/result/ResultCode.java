package com.body.food_ordering.result;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200,"success"),
    CREATE_SUCCESS(201,"create_success"),
    DELETE_SUCCESS(204,"delete_success"),
    BAD_REQUEST(400,"bad request"),
    INSUFFICIENT_BALANCE(400, "insufficient balance"),
    UNAUTHORIZED(401,"unauthorized"),
    EMAIL_PASSWORD_ERROR(401,"email_or_password_error"),
    FORBIDDEN(403,"forbidden"),
    USER_NOT_FOUND(404,"user_not_found"),
    STORE_NOT_FOUND(404,"store_not_found"),
    TYPE_NOT_FOUND(404,"type_not_found"),
    GOODS_NOT_FOUND(404,"goods_not_found"),
    ORDER_NOT_FOUND(404,"order_not_found"),
    EMAIL_CONFLICT(409,"email_conflict"),
    STORE_CONFLICT(409,"store_conflict"),
    RIDER_CONFLICT(409,"rider_conflict"),
    GOODS_CONFLICT(409,"goods_conflict"),
    ORDER_STATUS_ERROR(500,"order_status_error"),
    SQL_ERROR(500,"sql_error"),
    SYSTEM_ERROR(500,"system_error");

    private final Integer code;
    private final String msg;
    private ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

}
