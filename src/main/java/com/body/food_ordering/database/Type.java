package com.body.food_ordering.database;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("type")
public class Type {
    @TableId(type = IdType.AUTO)
    private Integer typeId;
    private String typeName;
}
