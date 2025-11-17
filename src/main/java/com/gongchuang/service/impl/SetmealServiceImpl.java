package com.gongchuang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gongchuang.common.CustomException;
import com.gongchuang.common.R;
import com.gongchuang.dao.SetmealDao;
import com.gongchuang.dao.SetmealDishDao;
import com.gongchuang.domain.Category;
import com.gongchuang.domain.Setmeal;
import com.gongchuang.domain.SetmealDish;
import com.gongchuang.dto.SetmealDto;
import com.gongchuang.service.CategoryService;
import com.gongchuang.service.SetmealDishService;
import com.gongchuang.service.SetmealService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SetmealServiceImpl extends ServiceImpl<SetmealDao, Setmeal> implements SetmealService {
    @Lazy
    @Autowired
    private SetmealDishService setmealDishService;

    @Lazy
    @Autowired
    private CategoryService categoryService;


    /**
     * 保存套餐和套餐对应的菜品
     *
     * @param setmealDto
     */
    @Override
    public void saveSetmealWithDish(SetmealDto setmealDto) {
        // 保存到套餐表
        this.save(setmealDto);

        // 保存菜品到套餐菜品关系表
        // 保存setmealId到setmeal_dish关系表中
        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();
        setmealDishes.stream().map(item -> {
            item.setSetmealId(setmealDto.getId());
            return item;
        }).collect(Collectors.toList());
        setmealDishService.saveBatch(setmealDishes);

    }

    /**
     * 删除套餐和对应的关系表数据
     *
     * @param ids
     */
    @Override
    public void deleteSetmealWithDish(List<Long> ids) {

        // 先判断status,如果是1，
        LambdaQueryWrapper<Setmeal> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Setmeal::getId, ids);
        wrapper.eq(Setmeal::getStatus, 1);
        // 调用MP的count
        long count = this.count(wrapper);
        if (count > 0) {
            // 不能删，抛出全局异常
            throw new CustomException("套餐正在售卖，不能删除！！！");
        }

        // 删除setmeal表中的数据
        this.removeByIds(ids);

        // 删除setmeal_dish关系表中的数据，
        // 根据关系表中的setmeal_id进行删除
        LambdaQueryWrapper<SetmealDish> wrapperDish = new LambdaQueryWrapper<>();
        wrapperDish.in(SetmealDish::getSetmealId, ids);
        // 删除
        setmealDishService.remove(wrapperDish);
    }

    /**
     * 根据套餐id查询套餐数据
     *
     * @param setmealId
     * @return
     */
    @Override
    public SetmealDto getSetmealDtoWithSetmealId(String setmealId) {
        // 根据套菜id查对应菜品（查套餐菜品关系表）
        LambdaQueryWrapper<SetmealDish> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SetmealDish::getSetmealId, setmealId);
        List<SetmealDish> dishes = setmealDishService.list(wrapper);

        // 查主表（Setmeal）
        Setmeal byId = this.getById(setmealId);

        // 根据分类id查分类表，得到分类名
        Category category = categoryService.getById(byId.getCategoryId());

        // 组装dto
        SetmealDto dto = new SetmealDto();
        BeanUtils.copyProperties(byId, dto);
        dto.setSetmealDishes(dishes);
        dto.setCategoryName(category.getName());

        return dto;
    }

    /**
     * 更新套餐详情
     * @param setmealDto
     * @return
     */
    @Override
    public void updateSetmealWithSetmealDto(SetmealDto setmealDto) {
        // 更新主表
        this.updateById(setmealDto);
        // 更新副表
        List<SetmealDish> setmealDishes = setmealDto.getSetmealDishes();
        setmealDishService.updateBatchById(setmealDishes);
    }


}
