package com.body.food_ordering.database.rider;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("rider")
public class Rider {
    @TableId(type = IdType.AUTO)
    private Integer riderId;
    private Integer userId;
}
