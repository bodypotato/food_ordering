package com.body.food_ordering.result;

import lombok.Data;

@Data
public class Result <T>{
    private ResultCode resultCode;
    private T data;

    public Result(){}

    private Result(ResultCode resultCode, T data){
        this.resultCode = resultCode;
        this.data = data;
    }

    public static<T> Result<T> success(ResultCode resultCode,T data){
        return new Result<T>(resultCode,data);
    }

    public static<T> Result<T> fail(ResultCode resultCode){
        return new Result<T>(resultCode,null);
    }
}
