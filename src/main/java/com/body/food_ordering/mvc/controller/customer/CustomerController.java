package com.body.food_ordering.mvc.controller.customer;


import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import com.body.food_ordering.database.order.dto.OrderMsgDTO;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.store.dto.StoreResponseDTO;
import com.body.food_ordering.database.user.dto.UpdatePasswordDTO;
import com.body.food_ordering.database.user.dto.UserPasswordDTO;
import com.body.food_ordering.database.user.dto.UserResponseDTO;
import com.body.food_ordering.mvc.controller.IController;
import com.body.food_ordering.mvc.service.customer.CustomerService;
import com.body.food_ordering.result.PageResult;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import com.body.food_ordering.security.principal.MyPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customer")
@Validated
public class CustomerController implements IController {
    @Autowired
    CustomerService customerService;

    @GetMapping("/profile")
    public Result<UserResponseDTO> getBaseMsg(){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        return Result.success(ResultCode.SUCCESS, customerService.getBaseMsg(principal.email()));
    }

    @GetMapping("/goods")
    public Result<PageResult<GoodsResponseDTO>> searchGoods(String keyword, @RequestParam(defaultValue = "1") Integer currentPage, @RequestParam(defaultValue = "10") Integer pageSize){

        return Result.success(ResultCode.SUCCESS, customerService.searchGoods(keyword,currentPage,pageSize));
    }

    @GetMapping("/stores")
    public Result<PageResult<StoreResponseDTO>> searchStore(String keyword, @RequestParam(defaultValue = "1") Integer currentPage, @RequestParam(defaultValue = "10") Integer pageSize){

        return Result.success(ResultCode.SUCCESS, customerService.searchStores(keyword,currentPage,pageSize));
    }

    @GetMapping("/stores/{storeId}/goods")
    public Result<List<GoodsResponseDTO>> getStoreGoods(@PathVariable Integer storeId){
        return Result.success(ResultCode.SUCCESS, customerService.getStoreGoods(storeId));
    }

    @GetMapping("/orders")
    public Result<List<OrderResponseDTO>> getOrder(@RequestParam(required = false) Boolean activeOnly){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS, customerService.getCustomerAllOrders(principal.email(),activeOnly));
    }

    @PostMapping("/orders")
    public Result<Boolean> orderGoods(@Validated @RequestBody OrderMsgDTO orderMsgDTO){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS, customerService.orderGoods(orderMsgDTO,principal.email()));
    }

    @PostMapping("/orders/{orderId}/payment")
    @PreAuthorize(" @orderCheck.customerCheck(#orderId,authentication.principal.email)")
    public Result<Boolean> payOrder(@PathVariable Integer orderId, @RequestBody UserPasswordDTO passwordDTO){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,customerService.payOrder(orderId,passwordDTO,principal.email()));
    }

    @PatchMapping("/orders/{orderId}/cancel")
    @PreAuthorize("hasRole('admin') or @orderCheck.customerCheck(#orderId,authentication.principal.email)")
    public Result<Boolean> cancelOrder(@PathVariable Integer orderId){

        return Result.success(ResultCode.SUCCESS, customerService.cancelOrder(orderId));
    }

    @PatchMapping("/orders/{orderId}/complete")
    @PreAuthorize(" @orderCheck.customerCheck(#orderId,authentication.principal.email)")
    public Result<Boolean> completeOrder(@PathVariable Integer orderId){
        return Result.success(ResultCode.SUCCESS, customerService.completeOrder(orderId));
    }

    @PatchMapping("/password")
    public Result<Boolean> updatePassword(@RequestBody @Validated UpdatePasswordDTO updatePasswordDTO) {
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,customerService.updatePassword(principal.email(),updatePasswordDTO));
    }

    @PatchMapping("/name")
    public Result<UserResponseDTO> updateName(@RequestParam String newName){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,customerService.updateName( principal.email(),newName));
    }
}
