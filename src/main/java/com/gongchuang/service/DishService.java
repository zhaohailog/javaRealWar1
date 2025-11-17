package com.gongchuang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gongchuang.domain.Dish;
import com.gongchuang.dto.DishDto;

public interface DishService extends IService<Dish> {
    // 保存菜品
    public void saveDishWihtFlavor(DishDto dishDto);

    // 查询菜品详情
    public DishDto getDishDtoById(Long id);

    // 修改菜品
    public void updateDishDto(DishDto dishDto);
}
