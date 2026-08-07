package com.body.food_ordering.mvc.controller.rider;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.rider.Rider;
import com.body.food_ordering.database.rider.dto.RiderResponseDTO;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.controller.IController;
import com.body.food_ordering.mvc.service.rider.RiderService;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import com.body.food_ordering.security.principal.MyPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rider")
@PreAuthorize("hasRole('rider')")
public class RiderController implements IController {
    @Autowired
    RiderService riderService;

    @GetMapping("/profile")
    public Result<RiderResponseDTO> getOwnMsg(){
        MyPrincipal myPrincipal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,riderService.getOwnMsg(myPrincipal.email()));
    }

    @GetMapping("/orders")
    public Result<List<OrderResponseDTO>> getAllOrders(){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,riderService.getAllOrders(principal.email()));
    }

    @GetMapping("/orders/pending")
    public Result<List<OrderResponseDTO>> getWaitingPickOrders(){
        return Result.success(ResultCode.SUCCESS,riderService.getWaitingPickOrders());
    }

    @PatchMapping("/orders/{orderId}/accept")
    public Result<Boolean> acceptOrder(@PathVariable Integer orderId){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,riderService.acceptOrder(orderId,principal.email()));
    }

    @PatchMapping("/orders/{orderId}/complete")
    @PreAuthorize("@orderCheck.riderCheck(#orderId,authentication.principal.email)")
    public Result<Boolean> completeOrder(@PathVariable Integer orderId){
        return Result.success(ResultCode.SUCCESS,riderService.completeOrder(orderId));
    }
}
