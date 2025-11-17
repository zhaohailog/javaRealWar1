package com.gongchuang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gongchuang.domain.Setmeal;
import com.gongchuang.dto.SetmealDto;

import java.util.List;

public interface SetmealService extends IService<Setmeal> {

    // 保存套餐和套餐对应的菜品
     void saveSetmealWithDish(SetmealDto setmealDto);

    // 删除套餐和对应的关系表数据
     void deleteSetmealWithDish(List<Long> ids);

    // 根据套餐id查询套餐数据
     SetmealDto getSetmealDtoWithSetmealId(String setmealId);

    // 更新套餐详情
     void updateSetmealWithSetmealDto(SetmealDto setmealDto);

}
