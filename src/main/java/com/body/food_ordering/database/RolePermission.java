package com.body.food_ordering.database;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("role_permission")
public class RolePermission {
    private Integer roleId;
    private Integer permissionId;

}
