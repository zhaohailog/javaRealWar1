package com.gongchuang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gongchuang.common.CustomException;
import com.gongchuang.dao.CategoryDao;
import com.gongchuang.domain.Category;
import com.gongchuang.domain.Dish;
import com.gongchuang.domain.Setmeal;
import com.gongchuang.service.CategoryService;
import com.gongchuang.service.DishService;
import com.gongchuang.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryDao, Category> implements CategoryService {
    // 自动注入菜品service
    @Autowired
    private DishService dishService;

    @Autowired
    private SetmealService setmealService;

    // 自定义删除
    // 查询菜品表和套餐表是否关联，如果关联不可以删除
    @Override
    public void customRemoveById(String id) {

        // 查询菜品表
        LambdaQueryWrapper<Dish> dishWrapper = new LambdaQueryWrapper<>();
        dishWrapper.eq(Dish::getCategoryId, id);
        long dishCount = dishService.count(dishWrapper);
        if (dishCount > 0) {
            // 关联，抛出异常
            throw new CustomException("菜品已经关联，不能删除！");
        }

        // 查询套餐表
        LambdaQueryWrapper<Setmeal> setmealWrapper = new LambdaQueryWrapper<>();
        setmealWrapper.eq(Setmeal::getCategoryId, id);
        long setmealCount = setmealService.count(setmealWrapper);
        if (setmealCount > 0) {
            // 关联，抛出异常
            throw new CustomException("套餐已经关联，不能删除！");
        }
        // 没关联，删除
        super.removeById(id);

    }
}
