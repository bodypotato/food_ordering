package com.body.food_ordering.exception;

import com.body.food_ordering.result.ResultCode;

public class BusinessException extends RuntimeException {
    ResultCode resultCode;
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
    }
}
