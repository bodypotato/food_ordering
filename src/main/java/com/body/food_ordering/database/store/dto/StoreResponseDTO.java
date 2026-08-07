package com.body.food_ordering.database.store.dto;

import com.body.food_ordering.database.store.Store;
import lombok.Data;

@Data
public class StoreResponseDTO {
    private Integer storeId;
    private String storeName;
    private String storeAddress;
    public static StoreResponseDTO toDTO(Store store){
        StoreResponseDTO dto = new StoreResponseDTO();
        dto.setStoreId(store.getStoreId());
        dto.setStoreName(store.getStoreName());
        dto.setStoreAddress(store.getStoreAddress());
        return dto;
    }
}
