package com.body.food_ordering.database.goods.dto;

import com.body.food_ordering.database.goods.Goods;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class GoodsResponseDTO {
    private Integer goodsId;
    private String goodsName;
    private BigDecimal goodsPrice;

    private String storeName;


    public static GoodsResponseDTO toDTO(Goods goods, String storeName){
        GoodsResponseDTO goodsResponseDTO = new GoodsResponseDTO();
        goodsResponseDTO.setGoodsId(goods.getGoodsId());
        goodsResponseDTO.setGoodsName(goods.getGoodsName());
        goodsResponseDTO.setGoodsPrice(goods.getGoodsPrice());
        goodsResponseDTO.setStoreName(storeName);
        return goodsResponseDTO;
    }
}
