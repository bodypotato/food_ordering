package com.body.food_ordering.mvc.service.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.body.food_ordering.database.GoodsType;
import com.body.food_ordering.database.Type;
import com.body.food_ordering.database.goods.Goods;
import com.body.food_ordering.database.goods.dto.GoodsCreateDTO;
import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.store.Store;
import com.body.food_ordering.database.store.dto.StoreMsgDTO;
import com.body.food_ordering.database.store.dto.StoreResponseDTO;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.*;
import com.body.food_ordering.mvc.service.IService;
import com.body.food_ordering.mvc.service.OrderService;
import com.body.food_ordering.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MerchantService implements IService {
    @Autowired
    OrderService orderService;

    @Autowired
    UserMapper userMapper;
    @Autowired
    StoreMapper storeMapper;
    @Autowired
    GoodsMapper goodsMapper;
    @Autowired
    TypeMapper typeMapper;
    @Autowired
    GoodsTypeMapper goodsTypeMapper;

    @Autowired
    PasswordEncoder passwordEncoder;

    public List<StoreResponseDTO> getOwnStore(String email){
        log.info("getOwnStore");
        User user = userMapper.getUserByEmail(email);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<Store>();
        wrapper.eq(Store::getUserId,user.getUserId());
        List<Store> stores = storeMapper.selectList(wrapper);

        List<StoreResponseDTO> storeResponseDTOS = stores.stream()
                .map(StoreResponseDTO::toDTO)
                .collect(Collectors.toList());

        return  storeResponseDTOS;
    }


    public List<GoodsResponseDTO> getStoreGoods(Integer storeId){
        Store store = storeMapper.selectById(storeId);
        if(store == null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        LambdaQueryWrapper<Goods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(Goods::getStoreId,store.getStoreId());
        List<Goods> goodsList = goodsMapper.selectList(goodsWrapper);
        List<GoodsResponseDTO> dtos = goodsList.stream()
                .map(goods-> GoodsResponseDTO.toDTO(goods,store.getStoreName()))
                .collect(Collectors.toList());
        return dtos;
    }

    public List<OrderResponseDTO> getStoreAllOrders(Integer storeId){
        Store store = storeMapper.selectById(storeId);
        if(store == null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        return orderService.getStoreAllOrders(store.getStoreId());
    }

    public List<OrderResponseDTO> getWaitAcceptOrders(Integer storeId){
        Store store = storeMapper.selectById(storeId);
        if(store == null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        return orderService.getWaitAcceptOrders(store.getStoreId());
    }

    public Boolean addStore(String email,StoreMsgDTO storeMsg){
        Store storeDB = storeMapper.getStore(storeMsg.getStoreName(),storeMsg.getStoreAddress());
        if(storeDB != null){
            throw new BusinessException(ResultCode.STORE_CONFLICT);
        }
        Store store = storeMsg.toStore();
        //查询用户
        User user = userMapper.getUserByEmail(email);
        if(user==null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if(userMapper.updateById(user)==0){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }

        store.setUserId(user.getUserId());

        if(storeMapper.insert(store)==0){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }
        return true;

    }

    public Boolean addGoods(GoodsCreateDTO goodsCreateDTO,String userEmail){
        //检查storeId是否存在
        LambdaQueryWrapper<Store> storeWrapper = new LambdaQueryWrapper<>();
        storeWrapper.eq(Store::getStoreId,goodsCreateDTO.getStoreId());
        Store store = storeMapper.selectOne(storeWrapper);
        if(store==null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        //判断是否为本人的商店
        User user =  userMapper.getUserByEmail(userEmail);
        if(user==null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if(!store.getUserId().equals(user.getUserId())){
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        //检查类型是否合法
        LambdaQueryWrapper<Type> typeWrapper = new LambdaQueryWrapper<>();
        typeWrapper.in(Type::getTypeId,goodsCreateDTO.getTypes());
        if(typeMapper.selectCount(typeWrapper)!= goodsCreateDTO.getTypes().size()){
            throw new BusinessException(ResultCode.TYPE_NOT_FOUND);
        }
        //检查goods名字是否重复
        LambdaQueryWrapper<Goods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(Goods::getStoreId,goodsCreateDTO.getStoreId())
                .eq(Goods::getGoodsName,goodsCreateDTO.getGoodsName());
        if(goodsMapper.selectCount(goodsWrapper)>0){
            throw new BusinessException(ResultCode.GOODS_CONFLICT);
        }

        Goods goods = goodsCreateDTO.toGoods();
        goodsMapper.insert(goods);
        List<GoodsType> goodsTypes = new ArrayList<>();
        for(Integer goodsTypeId : goodsCreateDTO.getTypes()){
            GoodsType goodsType = new GoodsType();
            goodsType.setGoodsId(goods.getGoodsId());
            goodsType.setTypeId(goodsTypeId);
            goodsTypes.add(goodsType);
        }

        goodsTypeMapper.insert(goodsTypes);
        return true;
    }

    public Boolean acceptOrder(Integer orderId){
        return orderService.merchantAcceptOrder(orderId);
    }

    public Boolean refuseOrder(Integer orderId){
        return orderService.merchantRefuseOrder(orderId);
    }

    public Boolean completeOrder(Integer orderId){
        return orderService.merchantCompleteOrder(orderId);
    }

    public Boolean editStore(Integer storeId,StoreMsgDTO newStoreMsgDTO,String userEmail){
        log.info(userEmail);
        Store store = storeMapper.selectById(storeId);
        if(store == null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }
        User user = userMapper.getUserByEmail(userEmail);
        if(user==null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if(!store.getUserId().equals(user.getUserId())){
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        store.setStoreName(newStoreMsgDTO.getStoreName());
        store.setStoreAddress(newStoreMsgDTO.getStoreAddress());
        storeMapper.updateById(store);
        return true;
    }
    public Boolean deleteStore(Integer storeId,String userEmail){
        Store store = storeMapper.selectById(storeId);
        if(store == null){
            throw new BusinessException(ResultCode.STORE_NOT_FOUND);
        }

        //判断是否为本人操作
        User user = userMapper.getUserByEmail(userEmail);
        if(user==null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if(!store.getUserId().equals(user.getUserId())){
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        //清除Goods和GoodsType表内与这个店铺关联的信息
        LambdaQueryWrapper<Goods> goodsWrapper = new LambdaQueryWrapper<>();
        goodsWrapper.eq(Goods::getStoreId,storeId);
        List<Integer> goodsIds = goodsMapper.selectList(goodsWrapper).stream()
                        .map(Goods::getGoodsId)
                        .collect(Collectors.toList());
        goodsMapper.delete(goodsWrapper);
        if (!goodsIds.isEmpty()) {
            LambdaQueryWrapper<GoodsType> goodsTypeWrapper = new LambdaQueryWrapper<>();
            goodsTypeWrapper.in(GoodsType::getGoodsId, goodsIds);
            goodsTypeMapper.delete(goodsTypeWrapper);
        }

        storeMapper.deleteById(store.getStoreId());


        return true;
    }

    //注销身份，移除所有店铺
    public Boolean logoutRole(String email, String password) {
        User user = userMapper.getUserByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getUserPassword())) {
            throw new BusinessException(ResultCode.EMAIL_PASSWORD_ERROR);
        }
        if (!"merchant".equals(user.getUserRole())) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }

        // 查出该用户所有店铺
        LambdaQueryWrapper<Store> storeWrapper = new LambdaQueryWrapper<>();
        storeWrapper.eq(Store::getUserId, user.getUserId());
        List<Integer> storeIds = storeMapper.selectList(storeWrapper)
                .stream()
                .map(Store::getStoreId)
                .collect(Collectors.toList());

        if (!storeIds.isEmpty()) {
            // 查出所有店铺下的商品
            LambdaQueryWrapper<Goods> goodsWrapper = new LambdaQueryWrapper<>();
            goodsWrapper.in(Goods::getStoreId, storeIds);
            List<Integer> goodsIds = goodsMapper.selectList(goodsWrapper)
                    .stream()
                    .map(Goods::getGoodsId)
                    .collect(Collectors.toList());

            if (!goodsIds.isEmpty()) {
                LambdaQueryWrapper<GoodsType> goodsTypeWrapper = new LambdaQueryWrapper<>();
                goodsTypeWrapper.in(GoodsType::getGoodsId, goodsIds);
                goodsTypeMapper.delete(goodsTypeWrapper);
            }
            goodsMapper.delete(goodsWrapper);
            storeMapper.delete(storeWrapper);
        }

        user.setUserRole("customer");
        userMapper.updateById(user);
        return true;
    }


}
