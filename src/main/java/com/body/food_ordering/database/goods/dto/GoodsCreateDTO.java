package com.body.food_ordering.database.goods.dto;



import com.body.food_ordering.database.goods.Goods;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class GoodsCreateDTO {
    @NotBlank
    private String goodsName;
    @NotNull
    private BigDecimal goodsPrice;
    @NotNull
    private Integer storeId;
    private List<Integer> types;

    public Goods toGoods() {
        Goods goods = new Goods();
        goods.setGoodsName(goodsName);
        goods.setGoodsPrice(goodsPrice);
        goods.setStoreId(storeId);
        return goods;
    }

}
