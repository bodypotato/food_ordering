package com.body.food_ordering.mvc.service.customer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.body.food_ordering.database.goods.Goods;
import com.body.food_ordering.database.goods.dto.GoodsResponseDTO;
import com.body.food_ordering.database.order.dto.OrderMsgDTO;
import com.body.food_ordering.database.order.dto.OrderResponseDTO;
import com.body.food_ordering.database.store.Store;
import com.body.food_ordering.database.store.dto.StoreResponseDTO;
import com.body.food_ordering.database.user.User;
import com.body.food_ordering.database.user.dto.UpdatePasswordDTO;
import com.body.food_ordering.database.user.dto.UserPasswordDTO;
import com.body.food_ordering.database.user.dto.UserResponseDTO;
import com.body.food_ordering.exception.BusinessException;
import com.body.food_ordering.mvc.mapper.*;
import com.body.food_ordering.mvc.service.EditMsgService;
import com.body.food_ordering.mvc.service.IService;
import com.body.food_ordering.mvc.service.OrderService;
import com.body.food_ordering.result.PageResult;
import com.body.food_ordering.result.Result;
import com.body.food_ordering.result.ResultCode;
import com.body.food_ordering.security.principal.MyPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
@Transactional
public class CustomerService implements IService {
    @Autowired
    OrderService orderService;

    @Autowired
    UserMapper userMapper;
    @Autowired
    GoodsMapper goodsMapper;
    @Autowired
    StoreMapper storeMapper;
    @Autowired
    EditMsgService editMsgService;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Cacheable(value="user",key="#email")
    public UserResponseDTO getBaseMsg(String email){
        User user = userMapper.getUserByEmail(email);
        if(user == null){
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return UserResponseDTO.toDTO(user);
    }

    //待修改：增加默认的精品keyword
    public PageResult<GoodsResponseDTO> searchGoods(String keyword, Integer currentPage, Integer pageSize){
        IPage<Goods> goodsPage = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(keyword!=null,Goods::getGoodsName, keyword);
        goodsMapper.selectPage(goodsPage,wrapper);

        List<Integer> storeIds = goodsPage.getRecords().stream()
                .map(Goods::getStoreId)
                .distinct()
                .collect(Collectors.<Integer>toList());

        LambdaQueryWrapper<Store> storeWrapper = new LambdaQueryWrapper<>();
        storeWrapper.in(Store::getStoreId, storeIds);
        List<Store> store = storeMapper.selectList(storeWrapper);
        if(store==null){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }

        Map<Integer,String> map = store.stream()
                .collect(Collectors.toMap(Store::getStoreId, Store::getStoreName));

        IPage<GoodsResponseDTO> dtoPage = goodsPage.convert(goods-> GoodsResponseDTO.toDTO(goods,map.get(goods.getStoreId())));
        if(dtoPage.getRecords()==null){
            throw new BusinessException(ResultCode.SYSTEM_ERROR);
        }

        return PageResult.success(dtoPage);
    }

    public PageResult<StoreResponseDTO> searchStores(String keyword, Integer currentPage, Integer pageSize){
        IPage<Store> storePage = new Page<>(currentPage, pageSize);
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Store::getStoreName, keyword);
        IPage<StoreResponseDTO> dtoPage = storeMapper.selectPage(storePage,wrapper).convert(StoreResponseDTO::toDTO);

        return PageResult.success(dtoPage);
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

    public List<OrderResponseDTO> getCustomerAllOrders(String email,Boolean activeOnly){
        return orderService.getCustomerAllOrders(email,activeOnly);
    }

    public Boolean orderGoods(OrderMsgDTO orderMsgDTO, String customerEmail){
        return orderService.orderGoods(orderMsgDTO,customerEmail);
    }

    public Boolean payOrder(Integer orderId, UserPasswordDTO userPasswordDTO,String userEmail){
        return orderService.customerPay(orderId,userPasswordDTO,userEmail);
    }


    public Boolean cancelOrder(Integer orderId){
        return orderService.customerCancelOrder(orderId);
    }

    public Boolean completeOrder(Integer orderId){
        return orderService.customerCompleteOrder(orderId);
    }

    public Boolean updatePassword(String email, UpdatePasswordDTO updatePasswordDTO) {
        return editMsgService.updatePassword(email,updatePasswordDTO);
    }

    public UserResponseDTO updateName(String email,String newName){
        return editMsgService.updateName(email,newName);
    }
}
