package com.body.food_ordering.autotask;

import com.body.food_ordering.mvc.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class OrderAutoCompleteTask {

    @Autowired
    private OrderService orderService;

    @Scheduled(fixedRate = 60000) // 每60秒执行一次
    public void autoComplete() {
        LocalDateTime timeout = LocalDateTime.now().minusMinutes(15); // 超过15分钟自动完成
        orderService.autoCompleteOrders(timeout);
    }
}