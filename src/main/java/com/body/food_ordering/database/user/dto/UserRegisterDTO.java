package com.body.food_ordering.database.user.dto;

import com.body.food_ordering.database.user.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UserRegisterDTO {
    @NotBlank
    @Length(max=20)
    private String userName;
    @NotBlank
    @Email
    @Length(min=6,max=50)
    private String userEmail;
    @NotBlank
    @Length(min=6,max=20)
    private String userPassword;

    private String userPhone;

    public User toUser(){
        User user = new User();
        user.setUserName(this.getUserName());
        user.setUserEmail(this.getUserEmail());
        user.setUserPassword(this.getUserPassword());
        user.setUserPhone(this.getUserPhone());
        return user;
    }

}
