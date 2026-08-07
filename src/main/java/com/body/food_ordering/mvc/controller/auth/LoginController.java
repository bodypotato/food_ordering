package com.body.food_ordering.mvc.controller.auth;

import com.body.food_ordering.database.user.dto.UserLoginDTO;
import com.body.food_ordering.mvc.service.auth.LoginService;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class LoginController {
    @Autowired
    LoginService loginService;

    @PostMapping("/login")
    public Result<String> login(@Validated @RequestBody UserLoginDTO userLoginDTO) {

        return Result.success(ResultCode.SUCCESS,loginService.login(userLoginDTO));
    }
}
