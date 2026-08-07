package com.body.food_ordering.mvc.service;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.goods.Goods;
import com.body.food_ordering.database.order.Order;
import com.body.food_ordering.database.order.OrderGoods;
import com.body.food_ordering.database.order.db.OrderItemsResponseDB;
import com.body.food_ordering.database.order.dto.OrderItems;
import com.body.food_ordering.database.order.dto.OrderItemsResponse;
import com.body.food_ordering.database.order.dto.OrderMsgDTO;
import com.body.food_ordering.database.order.OrderStatus;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.order.db.OrderResponseDB;
import com.body.food_ordering.database.rider.Rider;
import com.body.food_ordering.database.store.Store;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.database.user.dto.UserPasswordDTO;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.*;
import com.body.food_ordering.result.ResultCode;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@ConfigurationProperties(prefix = "order")
@Data
public class OrderService {
    @Autowired
    UserMapper userMapper;
    @Autowired
    StoreMapper storeMapper;
    @Autowired
    OrderMapper orderMapper;
    @Autowired
    GoodsMapper goodsMapper;
    @Autowired
    OrderGoodsMapper orderGoodsMapper;
    @Autowired
    RiderMapper riderMapper;

    @Autowired
    PasswordEncoder passwordEncoder;

    BigDecimal platformCommissionRate;
    //获取订单
    //Customer
    public List<OrderResponseDTO> getCustomerAllOrders(String userEmail,Boolean activeOnly){
        User user = userMapper.getUserByEmail(userEmail);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        List<OrderResponseDB> orderVOs = orderMapper.customerGetOrderMsg(userEmail,activeOnly);
        List<OrderItemsResponseDB> goodsVOs = orderMapper.customerGetGoods(userEmail,activeOnly);
        return assemble(orderVOs, goodsVOs);
    }

    //Merchant
    public List<OrderResponseDTO> getStoreAllOrders(Integer storeId){
        List<OrderResponseDB> orderVOs = orderMapper.merchantGetOrderMsg(storeId);
        List<OrderItemsResponseDB> goodsVOs = orderMapper.merchantGetGoods(storeId);
        return assemble(orderVOs, goodsVOs);
    }

    public List<OrderResponseDTO> getWaitAcceptOrders(Integer storeId){
        List<OrderResponseDB> orderVOs = orderMapper.merchantGetOrderMsg(storeId);
        List<OrderItemsResponseDB> goodsVOs = orderMapper.merchantGetGoods(storeId);
        List<OrderResponseDTO> orderResponseDTOS = assemble(orderVOs, goodsVOs);
        List<OrderResponseDTO> result = orderResponseDTOS.stream()
                .filter(orderResponseDTO -> orderResponseDTO.getStatus().getCode() == 1)
                .collect(Collectors.toList());
        return result;
    }

    //Rider
    public List<OrderResponseDTO> getRiderAllOrders(Integer riderId){
        List<OrderResponseDB> orderVOs = orderMapper.riderGetOrderMsg(riderId);
        List<OrderItemsResponseDB> goodsVOs = orderMapper.riderGetGoods(riderId);
        return  assemble(orderVOs, goodsVOs);
    }

    public List<OrderResponseDTO> getWaitingPickOrders(){
        List<OrderResponseDB> orderVOs = orderMapper.riderPickOrderMsg(OrderStatus.READY_FOR_PICKUP.getCode());
        List<OrderItemsResponseDB> goodsVOs = orderMapper.riderPickGoods(OrderStatus.READY_FOR_PICKUP.getCode());
        List<OrderResponseDTO> orderResponseDTOS = assemble(orderVOs, goodsVOs);
        List<OrderResponseDTO> result = orderResponseDTOS.stream()
                .filter(orderResponseDTO -> orderResponseDTO.getStatus().getCode() == 3)
                .collect(Collectors.toList());
        return result;
    }
    //组装
    public List<OrderResponseDTO> assemble(List<OrderResponseDB> orderDBs, List<OrderItemsResponseDB> goodsDBs){
        //建立映射，orderId->goodsVOs
        Map<Integer, List<OrderItemsResponse>> map = goodsDBs.stream()
                .collect(Collectors.groupingBy(OrderItemsResponseDB::getOrderId,Collectors.mapping(OrderItemsResponseDB::toDTO, Collectors.toList())));


        List<OrderResponseDTO> dtos = orderDBs.stream()
                .map(orderDB->{
                    List<OrderItemsResponse> goodsResponseDTOS =map.get(orderDB.getOrderId());
                    return orderDB.toDTO(goodsResponseDTOS);
                })
                .collect(Collectors.toList());
        return dtos;
    }

    //订单流转

    //用户下单
    public Boolean orderGoods(OrderMsgDTO orderMsgDTO, String customerEmail){
        //获取customer
        User user = userMapper.getUserByEmail(customerEmail);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        //判断商店是否存在
        Store store = storeMapper.selectById(orderMsgDTO.getStoreId());
        if(store==null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        //判断货物单的商品是否存在
        LambdaQueryWrapper<Goods> goodsWrapper = new LambdaQueryWrapper<>();
        List<Integer> goodsIds = orderMsgDTO.getGoodsMsg().stream()
                .map(OrderItems::getGoodsId)
                .collect(Collectors.toList());

        goodsWrapper.eq(Goods::getStoreId,store.getStoreId())
                .in(Goods::getGoodsId,goodsIds);
        List<Goods> goodsList = goodsMapper.selectList(goodsWrapper);
        if(goodsList.size()!=goodsIds.size()){
            throw new BusinessException(ResultCode.GOODS_NOT_FOUND);
        }

        //建立临时map,id->goods
        Map<Integer,Goods> idGoodsMap = goodsList.stream()
                .collect(Collectors.toMap(Goods::getGoodsId, Function.identity()));

        //初始化订单信息
        //获取总价

        BigDecimal orderSumPrice = orderMsgDTO.getGoodsMsg().stream()
                .map(orderItems->{
                    BigDecimal singlePrice = idGoodsMap.get(orderItems.getGoodsId()).getGoodsPrice();
                    Integer quantity = orderItems.getGoodsQuantity();
                    return singlePrice.multiply(BigDecimal.valueOf(quantity));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order(user,store.getStoreId(), orderMsgDTO.getDeliverAddress(),orderSumPrice);
        orderMapper.insert(order);

        List<OrderGoods> orderGoodsList = orderMsgDTO.getGoodsMsg().stream()
                .map(goodsMsg-> OrderGoods.toOrderGoods(order.getOrderId(),goodsMsg.getGoodsId(),idGoodsMap.get(goodsMsg.getGoodsId()).getGoodsPrice(),goodsMsg.getGoodsQuantity()))
                .collect(Collectors.toList());

        orderGoodsMapper.insert(orderGoodsList);

        return true;
    }

    //用户付款
    public Boolean customerPay(Integer orderId, UserPasswordDTO userPasswordDTO, String userEmail){
        User user = userMapper.getUserByEmail(userEmail);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if(!passwordEncoder.matches(userPasswordDTO.getUserPassword(),user.getUserPassword())){
            log.info("password error");
            log.info(userPasswordDTO.getUserPassword());
            log.info(userEmail);
            return false;
        }
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.PENDING_PAY.getCode())){

            return false;
        }
        if(user.getUserBalance().subtract(order.getOrderSumPrice().add(order.getRiderServiceFee())).compareTo(BigDecimal.ZERO)<0){
            throw new BusinessException(ResultCode.INSUFFICIENT_BALANCE);
        }
        user.setUserBalance(user.getUserBalance().subtract(order.getOrderSumPrice().add(order.getRiderServiceFee())));
        order.setStatus(OrderStatus.PENDING_ACCEPTANCE.getCode());
        userMapper.updateById(user);
        orderMapper.updateById(order);

        return true;
    }

    //用户取消订单
    public Boolean customerCancelOrder(Integer orderId){
        //订单在备餐中以后不能取消
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(order.getStatus()>= OrderStatus.PREPARING.getCode() && order.getStatus()<= OrderStatus.DELIVERED.getCode()){
            return false;
        }
        if(order.getStatus().equals(OrderStatus.PENDING_PAY.getCode())){
            order.setStatus(OrderStatus.CANCELLED_BY_CUSTOMER.getCode());
            orderMapper.updateById(order);
            return true;
        }
        order.setStatus(OrderStatus.CANCELLED_BY_CUSTOMER.getCode());
        order.setCompleteTime(LocalDateTime.now());
        orderMapper.updateById(order);
        //退款
        User user = userMapper.getUserByEmail(order.getCustomerEmail());
        user.setUserBalance(user.getUserBalance().add(order.getOrderSumPrice().add(order.getRiderServiceFee())));
        userMapper.updateById(user);
        return true;
    }

    //用户完成订单
    public Boolean customerCompleteOrder(Integer orderId){
        Order order =  orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.DELIVERED.getCode())){
            log.info("status error");
            return false;
        }
        order.setStatus(OrderStatus.COMPLETED.getCode());
        order.setCompleteTime(LocalDateTime.now());
        orderMapper.updateById(order);
        if(!merchantRiderSettle(orderId)){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return true;
    }

    //商家接单
    public Boolean merchantAcceptOrder(Integer orderId){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.PENDING_ACCEPTANCE.getCode())){
            return false;
        }
        order.setStatus(OrderStatus.PREPARING.getCode());
        orderMapper.updateById(order);
        return true;
    }
    
    //商家拒单
    public Boolean merchantRefuseOrder(Integer orderId){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.PENDING_ACCEPTANCE.getCode())){
            return false;
        }
        order.setStatus(OrderStatus.CANCELLED_BY_MERCHANT.getCode());
        order.setCompleteTime(LocalDateTime.now());
        orderMapper.updateById(order);
        //给用户退钱
        User customer = userMapper.getUserByEmail(order.getCustomerEmail());
        customer.setUserBalance(customer.getUserBalance().add(order.getOrderSumPrice().add(order.getRiderServiceFee())));
        userMapper.updateById(customer);
        return true;
    }

    //商家出餐
    public Boolean merchantCompleteOrder(Integer orderId){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.PREPARING.getCode())){
            return false;
        }
        order.setStatus(OrderStatus.READY_FOR_PICKUP.getCode());
        orderMapper.updateById(order);
        return true;
    }

    //商家和骑手获取钱
    public Boolean merchantRiderSettle(Integer orderId){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.COMPLETED.getCode())){
            return false;
        }
        Store store = storeMapper.selectById(order.getStoreId());
        if(store == null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        Integer merchantId = store.getUserId();
        User merchant = userMapper.selectById(merchantId);
        if(merchant == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        //平台抽成

        BigDecimal merchantGetMoney = order.getOrderSumPrice().multiply(BigDecimal.ONE.subtract(platformCommissionRate));
        merchant.setUserBalance(merchant.getUserBalance().add(merchantGetMoney));
        userMapper.updateById(merchant);
        //骑手配送费
        Rider rider = riderMapper.selectById(order.getRiderId());
        if(rider == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        User userRider = userMapper.selectById(rider.getUserId());

        userRider.setUserBalance(userRider.getUserBalance().add(order.getRiderServiceFee()));
        userMapper.updateById(userRider);
        return true;
    }

    //骑手接单
    public Boolean riderAcceptOrder(Integer orderId,String riderEmail){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.READY_FOR_PICKUP.getCode())){
            return false;
        }
        //获取骑手的工号
        User riderUser = userMapper.getUserByEmail(riderEmail);
        if(riderUser == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        LambdaQueryWrapper<Rider> riderWrapper  = new LambdaQueryWrapper<>();
        riderWrapper.eq(Rider::getUserId,riderUser.getUserId());
        Rider rider = riderMapper.selectOne(riderWrapper);

        order.setStatus(OrderStatus.DELIVERING.getCode());
        order.setRiderId(rider.getRiderId());

        orderMapper.updateById(order);

        return true;
    }

    //骑手完成配送
    public Boolean riderCompleteOrder(Integer orderId){
        Order order = orderMapper.selectById(orderId);
        if(order == null){
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        if(!order.getStatus().equals(OrderStatus.DELIVERING.getCode())){
            return false;
        }
        order.setStatus(OrderStatus.DELIVERED.getCode());
        order.setDeliveredTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return true;
    }

    //超时自动完成订单
    public void autoCompleteOrders(LocalDateTime timeout) {
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getStatus, OrderStatus.DELIVERED.getCode())
                        .lt(Order::getDeliveredTime, timeout)
        );
        for (Order order : orders) {
            customerCompleteOrder(order.getOrderId());
        }
    }
}