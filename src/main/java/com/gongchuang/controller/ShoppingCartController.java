package com.gongchuang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gongchuang.common.BaseContext;
import com.gongchuang.common.R;
import com.gongchuang.domain.ShoppingCart;
import com.gongchuang.service.ShoppingCartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车，控制层
 */
@Tag(name = "购物车")
@RestController
@RequestMapping("/shoppingCart")
@Slf4j
public class ShoppingCartController {
    @Autowired
    private  ShoppingCartService shoppingCartService;
    /**
     * 添加购物车
     *
     * @param shoppingCart
     * @return
     */
    @Operation(summary = "添加购物车")
    @PostMapping("/add")
    public R<ShoppingCart> addShoppingCart(@RequestBody ShoppingCart shoppingCart) {
        log.info("添加到购物车数据: {}", shoppingCart);
        // 设置用户id
        shoppingCart.setUserId(BaseContext.getContext());
        // 查询条件构造器创建
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, BaseContext.getContext());
        // 判断是添加套餐或者是菜品到购物车
        if (shoppingCart.getDishId() == null) {
            // 套餐
            wrapper.eq(ShoppingCart::getSetmealId, shoppingCart.getSetmealId());
        } else {
            // 菜品
            wrapper.eq(ShoppingCart::getDishId, shoppingCart.getDishId());
        }
        ShoppingCart cart = shoppingCartService.getOne(wrapper);
        if (cart == null) {
            // 如果为空，第一次添加，设置数量为1
            shoppingCart.setNumber(1);
            shoppingCartService.save(shoppingCart);

        } else {
            // 不为空，不是第一次添加，修改表，数量+1
            cart.setNumber(cart.getNumber() + 1);
            shoppingCartService.updateById(cart);
        }
        return R.success(cart == null ? shoppingCart : cart);
    }

    /**
     * 获取购物车列表（不分页）
     *
     * @return
     */
    @Operation(summary = "获取购物车列表（不分页）")
    @GetMapping("/list")
    public R<List<ShoppingCart>> listShoppingCart() {
        // 创建查询构造器（根据userId)
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, BaseContext.getContext());
        List<ShoppingCart> list = shoppingCartService.list(wrapper);
        return R.success(list);
    }

    /**
     * 根据菜品id或套餐id减少num
     *
     * @param shoppingCart
     * @return
     */
    @Operation(summary = "根据菜品id或套餐id减少num")
    @PostMapping("/sub")
    public R<String> subShoppingCart(@RequestBody ShoppingCart shoppingCart) {
        // 查询
        LambdaQueryWrapper<ShoppingCart> qWrapper = new LambdaQueryWrapper<>();
        qWrapper.eq(shoppingCart.getSetmealId() != null, ShoppingCart::getSetmealId, shoppingCart.getSetmealId());
        qWrapper.eq(ShoppingCart::getUserId, BaseContext.getContext());
        qWrapper.eq(shoppingCart.getDishId() != null, ShoppingCart::getDishId, shoppingCart.getDishId());
        ShoppingCart cart = shoppingCartService.getOne(qWrapper);
        cart.setNumber(cart.getNumber() - 1);

        // 如果减的结果为0，就删除。否则更新
        if (cart.getNumber() <= 0) {
            shoppingCartService.removeById(cart.getId());
        } else {
            // 更新
            shoppingCartService.updateById(cart);
        }
        return R.success("数量减1成功");
    }

    /**
     * 清空购物车
     *
     * @return
     */
    @Operation(summary = "清空购物车")
    @DeleteMapping("/clean")
    public R<String> removeAllShoppingCart() {
        LambdaQueryWrapper<ShoppingCart> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShoppingCart::getUserId, BaseContext.getContext());
        shoppingCartService.remove(wrapper);
        return R.success("购物车清空成功");
    }
}
