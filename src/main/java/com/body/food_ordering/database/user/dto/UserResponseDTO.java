package com.body.food_ordering.database.user.dto;

import com.body.food_ordering.database.user.User;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserResponseDTO {
    private String userName;
    private String userEmail;
    private String userRole;

    private BigDecimal userBalance;
    private BigDecimal userLoan;
    private String userPhone;

    public static UserResponseDTO toDTO(User user){
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setUserName(user.getUserName());
        userResponseDTO.setUserEmail(user.getUserEmail());
        userResponseDTO.setUserRole(user.getUserRole());
        userResponseDTO.setUserBalance(user.getUserBalance());
        userResponseDTO.setUserLoan(user.getUserLoan());
        userResponseDTO.setUserPhone(user.getUserPhone());

        return userResponseDTO;
    }
}
