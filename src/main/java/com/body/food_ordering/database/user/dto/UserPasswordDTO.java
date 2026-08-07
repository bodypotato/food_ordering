package com.body.food_ordering.database.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserPasswordDTO {
    @NotBlank
    private String userPassword;
}
