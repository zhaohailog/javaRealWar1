package com.gongchuang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gongchuang.common.R;
import com.gongchuang.domain.Orders;
import com.gongchuang.service.OrdersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 订单
 */
@Tag(name = "订单")
@RestController
@RequestMapping("/order")
@Slf4j
public class OrdersController {
    @Autowired
    private OrdersService ordersService;

    /**
     * 提交订单
     * @param orders
     * @return
     */
    @Operation(summary = "提交订单")
    @PostMapping("/submit")
    public R<String> submitOrder(@RequestBody Orders orders) {
        log.info("订单提交orders: {}", orders);
        ordersService.submitOrder(orders);
        return  R.success("订单提交成功！");
    }

    /**
     * 前端，分页查询订单列表
     * @param page
     * @param pageSize
     * @return
     */
    @Operation(summary = "移动端分页查询订单列表")
    @GetMapping("userPage")
    public R<Page<Orders>> page(Integer page, Integer pageSize) {
        log.info("分页page: {}", page);
        log.info("分页pageSize: {}", pageSize);

        Page<Orders> ordersPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Orders::getOrderTime);
        Page<Orders> nordersPage = ordersService.page(ordersPage,wrapper);
        return R.success(nordersPage);
    }



    /**
     * 后台，分页查询订单列表
     * @param page
     * @param pageSize
     * @return
     */
    @Operation(summary = "管理台分页查询订单列表")
    @GetMapping("/page")
    public R<Page<Orders>> pages(String number, String beginTime, String endTime, Integer page, Integer pageSize) {
        log.info("分页page: {}", page);
        log.info("分页pageSize: {}", pageSize);
        log.info("订单号: {}", number);
        log.info("开始时间: {}", beginTime);
        log.info("结束时间: {}", endTime);
        Page<Orders> ordersPage = new Page<>(page, pageSize);
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime begin = null;
        LocalDateTime end = null;
        if (beginTime != null) {
            begin = LocalDateTime.parse(beginTime, formatter);
            end = LocalDateTime.parse(endTime, formatter);
        }

        // 订单号
        wrapper.eq(number != null, Orders::getNumber, number);
        wrapper.orderByDesc(Orders::getOrderTime);
        //开始和结束时间和orderTime对比。
        wrapper.ge(beginTime != null, Orders::getOrderTime, begin).le(endTime != null, Orders::getOrderTime, end);
        Page<Orders> nordersPage = ordersService.page(ordersPage,wrapper);
        return R.success(nordersPage);
    }

    /**
     *  后台，修改状态
     * @param
     * @return
     */
    @Operation(summary = "修改状态")
    @PutMapping
    public R<String> sendFoodToUser(@RequestBody Orders orders) {
        Orders order = ordersService.getById(orders.getId());
        order.setStatus(orders.getStatus());
        ordersService.updateById(order);
        return R.success("派送成功!!!");
    }
}
