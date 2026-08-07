package com.body.food_ordering.mvc.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.body.food_ordering.database.goods.db.GoodsResponseDB;
import com.body.food_ordering.database.order.Order;
import com.body.food_ordering.database.order.db.OrderItemsResponseDB;
import com.body.food_ordering.database.order.db.OrderResponseDB;
import io.lettuce.core.dynamic.annotation.Param;

import java.util.List;

public interface OrderMapper extends BaseMapper<Order> {
    //Customer
    List<OrderResponseDB> customerGetOrderMsg(@Param("email") String email, @Param("activeOnly") Boolean activeOnly);
    List<OrderItemsResponseDB> customerGetGoods(@Param("email")  String email, @Param("activeOnly") Boolean activeOnly);

    //Merchant
    List<OrderResponseDB> merchantGetOrderMsg(@Param("storeId") Integer storeId);
    List<OrderItemsResponseDB> merchantGetGoods(@Param("storeId") Integer storeId);

    //Rider
    List<OrderResponseDB> riderGetOrderMsg(@Param("riderId") Integer riderId);
    List<OrderItemsResponseDB> riderGetGoods(@Param("riderId") Integer riderId);

    //Rider接单
    List<OrderResponseDB> riderPickOrderMsg(@Param("orderId") Integer status);
    List<OrderItemsResponseDB> riderPickGoods(@Param("orderId") Integer status);
}
