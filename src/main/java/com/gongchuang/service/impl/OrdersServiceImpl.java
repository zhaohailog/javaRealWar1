package com.gongchuang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gongchuang.common.BaseContext;
import com.gongchuang.dao.OrdersDao;
import com.gongchuang.dao.ShoppingCartDao;
import com.gongchuang.domain.*;
import com.gongchuang.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersDao,Orders> implements OrdersService {
    @Autowired
    private UserService userService;

    @Autowired
    private AddressBookService addressBookService;

    @Autowired
    private ShoppingCartService shoppingCartService;

    @Autowired
    private OrderDetailService orderDetailService;

    /**
     * 提交订单
     * @param orders
     */
    @Override
    public void submitOrder(Orders orders) {
        // 需要操作4个表：user/ address_book/ orders/ orders_detail

        // 1.获取用户数据
        String userId = BaseContext.getContext().toString();
        log.info("提交订单，用户id:{}", userId);
        User user = userService.getById(userId); // 用户数据
        // 2.获取地址数据，根据addressBookId
        AddressBook addressBook = addressBookService.getById(orders.getAddressBookId());

        // 3.获取购物车数据
        LambdaQueryWrapper<ShoppingCart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ShoppingCart::getUserId, userId);
        List<ShoppingCart> shoppingCartListlist = shoppingCartService.list(queryWrapper);

        // 4.存订单
        // AtomicInteger,线程安全，多线程等复杂情况保证数据正确。原子操作
        AtomicInteger atomicInteger = new AtomicInteger(0); // 总金额
        shoppingCartListlist.forEach(shoppingCart -> {
            atomicInteger.getAndAdd(shoppingCart.getAmount().multiply(BigDecimal.valueOf(shoppingCart.getNumber())).intValue());
        });
        orders.setAmount(BigDecimal.valueOf(atomicInteger.get())); // 总金额
        orders.setNumber(UUID.randomUUID().toString()); // 订单号
        orders.setStatus(2); // 订单状态
        orders.setUserId( BaseContext.getContext()); // 用户Id
        orders.setOrderTime(LocalDateTime.now()); // 下单时间
        orders.setCheckoutTime(LocalDateTime.now()); // 结账时间

        String name = user.getName() == null ? "" : user.getName();
        orders.setUserName(name); // 用户名
        orders.setPhone(addressBook.getPhone()); // 手机号

        // 地址得单独获取，否则会出错！！！
        String province = addressBook.getProvinceName() == null ? "" : addressBook.getProvinceName();
        String city = addressBook.getCityName() == null ? "" : addressBook.getCityName();
        String district = addressBook.getDistrictName() == null ? "" : addressBook.getDistrictName();
        String detail =  addressBook.getDetail();
        String address = province + city + district + detail;

        orders.setAddress(address); // 详细地址
        orders.setConsignee(addressBook.getConsignee()); // 收货人


        boolean save = this.save(orders);
        log.info("订单到数据库数据是：{}", orders);
        log.info("订单到数据库数据结果：{}", save);
        // 存完订单，再根据订单号获取订单对象（订单id）
        LambdaQueryWrapper<Orders> ordersLambdaQueryWrapper = new LambdaQueryWrapper<>();
        ordersLambdaQueryWrapper.eq(Orders::getNumber, orders.getNumber());
        Orders one = this.getOne(ordersLambdaQueryWrapper);
        Long ordersId = one.getId();

        // 5.订单详情
        List<OrderDetail> orderDetailList =  shoppingCartListlist.stream().map(item -> {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(item, orderDetail);
            orderDetail.setOrderId(ordersId);
            return orderDetail;
        }).collect(Collectors.toList());
        orderDetailService.saveBatch(orderDetailList);

        // 6.删除购物车
        shoppingCartService.remove(queryWrapper);

    }
}
