package com.body.food_ordering.database.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer userId;
    private String userName;
    private String userPassword;
    private String userEmail;
    private String userRole;

    private BigDecimal userBalance;
    private BigDecimal userLoan;
    private String userPhone;

    public void passwordEncoding(PasswordEncoder passwordEncoder) {
        this.setUserPassword(passwordEncoder.encode(this.getUserPassword()));
    }
}
