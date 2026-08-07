package com.body.food_ordering.database.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserBaseMsgDTO {
    @NotBlank
    private String userName;
    @NotBlank
    private String userEmail;
    @NotBlank
    private String userPhone;
}
