package com.body.food_ordering.database.store.dto;

import com.body.food_ordering.database.store.Store;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class StoreMsgDTO {
    @NotBlank
    @Length(min = 1, max = 100)
    private String storeName;
    @NotBlank
    @Length(min = 1, max = 100)
    private String storeAddress;
    public Store toStore() {
        Store store = new Store();
        store.setStoreName(storeName);
        store.setStoreAddress(storeAddress);
        return store;
    }
}
