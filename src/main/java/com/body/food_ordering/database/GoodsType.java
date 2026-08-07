package com.body.food_ordering.database;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("goods_type")
public class GoodsType {
    private Integer goodsId;
    private Integer typeId;
}