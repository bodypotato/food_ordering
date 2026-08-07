package com.body.food_ordering.exception;

import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import jakarta.validation.ConstraintViolationException;
import jakarta.xml.bind.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalException {

    @ExceptionHandler(BusinessException.class)
    public Result<Boolean> handleBusinessException(BusinessException e) {
        return Result.fail(e.resultCode);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Boolean> handleValidationException(MethodArgumentNotValidException e) {
        return Result.fail(ResultCode.BAD_REQUEST);
    }
    @ExceptionHandler(value = AccessDeniedException.class)
    public Result<Boolean> accessException(AccessDeniedException e){
        log.error("accessException",e);
        return Result.fail(ResultCode.FORBIDDEN);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Boolean> handleConstraintViolationException(ConstraintViolationException e) {
        return Result.fail(ResultCode.BAD_REQUEST);
    }

    @ExceptionHandler(MyBatisSystemException.class)
    public Result<Boolean> handleMyBatisSystemException(MyBatisSystemException e) {
        log.error("handleMyBatisSystemException",e);
        return Result.fail(ResultCode.SQL_ERROR);
    }
    @ExceptionHandler(Exception.class)
    public Result<Boolean> handleException(Exception e) {
        return Result.fail(ResultCode.SYSTEM_ERROR);
    }
}
