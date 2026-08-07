package com.body.food_ordering.database.goods.db;

import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GoodsResponseDB {
    private String goodsName;
    private BigDecimal goodsPrice;
    private String storeName;
    private Integer orderId;
    public GoodsResponseDTO toDTO(){
        GoodsResponseDTO goodsDTO = new GoodsResponseDTO();
        goodsDTO.setGoodsName(goodsName);
        goodsDTO.setGoodsPrice(goodsPrice);
        goodsDTO.setStoreName(storeName);
        return goodsDTO;
    }
}
