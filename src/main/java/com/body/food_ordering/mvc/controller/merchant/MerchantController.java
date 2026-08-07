package com.body.food_ordering.mvc.controller.merchant;

import com.body.food_ordering.database.goods.dto.GoodsCreateDTO;
import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.store.dto.StoreMsgDTO;
import com.body.food_ordering.database.store.dto.StoreResponseDTO;
import com.body.food_ordering.database.user.dto.UserPasswordDTO;
import com.body.food_ordering.mvc.service.merchant.MerchantService;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import com.body.food_ordering.security.principal.MyPrincipal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("merchant")
@Validated
@PreAuthorize("hasRole('merchant')")
public class MerchantController {
    @Autowired
    MerchantService merchantService;

    @GetMapping("/stores/mine")
    public Result<List<StoreResponseDTO>> getOwnStore(){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,merchantService.getOwnStore(principal.email()));
    }

    @GetMapping("/stores/{storeId}/goods")
    public Result<List<GoodsResponseDTO>> getStoreGoods(@PathVariable Integer storeId){
        return Result.success(ResultCode.SUCCESS,merchantService.getStoreGoods(storeId));
    }

    @GetMapping("/stores/{storeId}/orders")
    public Result<List<OrderResponseDTO>> getStoreAllOrders(@PathVariable Integer storeId){
        return Result.success(ResultCode.SUCCESS,merchantService.getStoreAllOrders(storeId));
    }

    @GetMapping("/stores/{storeId}/orders/pending")
    public Result<List<OrderResponseDTO>> getWaitAcceptOrders(@PathVariable Integer storeId){
        return Result.success(ResultCode.SUCCESS,merchantService.getWaitAcceptOrders(storeId));
    }

    @PostMapping("/stores")
    public Result<Boolean> addStore(@Validated @RequestBody StoreMsgDTO storeMsg){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,merchantService.addStore(principal.email(),storeMsg));
    }

    //用户只能往自己的商铺添加物品
    @PostMapping("/goods")
    public Result<Boolean> addGoods(@Validated @RequestBody GoodsCreateDTO goodsCreateDTO){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,merchantService.addGoods(goodsCreateDTO,principal.email()));
    }

    @PatchMapping("/orders/{orderId}/accept")
    @PreAuthorize("@orderCheck.merchantCheck(#orderId,authentication.principal.email)")
    public Result<Boolean> acceptOrder(@PathVariable Integer orderId){
        return Result.success(ResultCode.SUCCESS,merchantService.acceptOrder(orderId));
    }

    @PatchMapping("/orders/{orderId}/refuse")
    @PreAuthorize("@orderCheck.merchantCheck(#orderId,authentication.principal.email)")
    public Result<Boolean> refuseOrder(@PathVariable Integer orderId){
        return Result.success(ResultCode.SUCCESS,merchantService.refuseOrder(orderId));
    }

    @PatchMapping("/orders/{orderId}/complete")
    @PreAuthorize("@orderCheck.merchantCheck(#orderId,authentication.principal.email)")
    public Result<Boolean> completeOrder(@PathVariable Integer orderId){
        return Result.success(ResultCode.SUCCESS,merchantService.completeOrder(orderId));
    }

    @PutMapping("/stores/{storeId}")
    public Result<Boolean> editStore(@PathVariable @NotNull Integer storeId, @Validated @RequestBody StoreMsgDTO newStoreMsgDTO){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,merchantService.editStore(storeId,newStoreMsgDTO, principal.email()));
    }

    @DeleteMapping("/stores/{storeId}")
    public Result<Boolean> deleteStore(@PathVariable Integer storeId){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,merchantService.deleteStore(storeId,principal.email()));
    }

    @PostMapping("/logout")
    public Result<Boolean> logoutRole(@RequestBody @Validated UserPasswordDTO userPasswordDTO){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,merchantService.logoutRole(principal.email(), userPasswordDTO.getUserPassword()));
    }
}
