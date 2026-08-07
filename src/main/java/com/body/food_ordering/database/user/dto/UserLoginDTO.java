package com.body.food_ordering.database.user.dto;

import com.body.food_ordering.database.user.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class UserLoginDTO {
    @Email
    @Length(min=6,max=50)
    String userEmail;
    @NotBlank
    @Length(min = 6, max = 20)
    String userPassword;

    public User toUser() {
        User user = new User();
        user.setUserEmail(this.getUserEmail());
        user.setUserPassword(this.getUserPassword());
        return user;
    }
}
