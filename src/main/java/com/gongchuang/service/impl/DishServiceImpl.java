package com.gongchuang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gongchuang.dao.DishDao;
import com.gongchuang.domain.Dish;
import com.gongchuang.domain.DishFlavor;
import com.gongchuang.dto.DishDto;
import com.gongchuang.service.DishFlavorService;
import com.gongchuang.service.DishService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional // 操作两个表，开启事务
public class DishServiceImpl extends ServiceImpl<DishDao, Dish> implements DishService {
    @Autowired
    private DishFlavorService dishFlavorService;
    /**
     * 保存菜品
     * @param dishDto
     */
    @Override
    public void saveDishWihtFlavor(DishDto dishDto) {
        // 保存菜品
        super.save(dishDto);
        // 保存口味（dish_flavor表）
        // 获取菜品id,赋值给dish_flavor表的dish
        Long dishId = dishDto.getId();
        List<DishFlavor> flavors = dishDto.getFlavors();
        flavors.forEach(flavor -> {
            flavor.setDishId(dishId);
        });
        // 保存
        dishFlavorService.saveBatch(flavors);
    }

    /**
     * 查询菜品详情
     * @param id
     * @return
     */
    @Override
    public DishDto getDishDtoById(Long id) {
        ///  查询dish表
        Dish dish = this.getById(id);
        // 创建DishDto
        DishDto dishDto = new DishDto();
        // 深度拷贝
        BeanUtils.copyProperties(dish, dishDto);
        // 查询dish_flavor
        LambdaQueryWrapper<DishFlavor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DishFlavor::getDishId, id);
        List<DishFlavor> list = dishFlavorService.list(queryWrapper);
        dishDto.setFlavors(list);
        return dishDto;
    }

    /**
     * 修改菜品
     * @param dishDto
     */
    @Override
    public void updateDishDto(DishDto dishDto) {
        // 更新dish表
        this.updateById(dishDto);

        // 先删除dish_flavor中的根据dish_id
        LambdaQueryWrapper<DishFlavor> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DishFlavor::getDishId, dishDto.getId());
        dishFlavorService.remove(queryWrapper);

        // 再添加
        List<DishFlavor> flavors = dishDto.getFlavors();
        flavors.forEach(flavor -> {
            flavor.setDishId(dishDto.getId());
        });
        dishFlavorService.saveBatch(dishDto.getFlavors());
    }
}
