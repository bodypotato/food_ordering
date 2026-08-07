package com.body.food_ordering.database.rider.dto;

import lombok.Data;

@Data
public class RiderResponseDTO {
    private Integer riderId;
    private String riderName;
    public RiderResponseDTO() {}
    public RiderResponseDTO(Integer riderId, String riderName) {
        this.riderId = riderId;
        this.riderName = riderName;
    }
    public static RiderResponseDTO toDTO(Integer id, String riderName) {
        RiderResponseDTO riderResponseDTO = new RiderResponseDTO();
        riderResponseDTO.setRiderId(id);
        riderResponseDTO.setRiderName(riderName);
        return riderResponseDTO;
    }
}
