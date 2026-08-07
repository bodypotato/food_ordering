package com.body.food_ordering.mvc.controller.auth;


import com.body.food_ordering.database.user.dto.UserRegisterDTO;
import com.body.food_ordering.mvc.controller.IController;
import com.body.food_ordering.mvc.service.auth.RegisterService;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/auth")
public class RegisterController implements IController {
    @Autowired
    RegisterService registerService;

    @PostMapping("/register")
    public Result<Boolean> create(@RequestBody @Validated UserRegisterDTO userRegisterDTO) {

        return Result.success(ResultCode.CREATE_SUCCESS, registerService.create(userRegisterDTO));
    }
}



