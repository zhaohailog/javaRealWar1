package com.gongchuang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gongchuang.domain.Orders;

public interface OrdersService extends IService<Orders> {

    // 提交订单
    public void submitOrder(Orders orders);
}
