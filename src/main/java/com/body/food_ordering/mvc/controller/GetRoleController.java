package com.body.food_ordering.mvc.controller;

import com.body.food_ordering.database.store.dto.StoreMsgDTO;
import com.body.food_ordering.mvc.service.GetRoleService;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import com.body.food_ordering.security.principal.MyPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/roles")
@PreAuthorize("hasRole('customer')")
public class GetRoleController implements IController{
    @Autowired
    GetRoleService getRoleService;

    @PostMapping("/merchant")
    public Result<Boolean> toBeMerchant(@Validated @RequestBody StoreMsgDTO storeMsg){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,getRoleService.toBeMerchant(principal.email(),storeMsg));
    }

    @PostMapping("/rider")
    public Result<Boolean> toBeRider(){
        MyPrincipal principal = (MyPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return Result.success(ResultCode.SUCCESS,getRoleService.toBeRider(principal.email()));
    }
}

