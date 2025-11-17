package com.gongchuang.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gongchuang.common.R;
import com.gongchuang.domain.Category;
import com.gongchuang.domain.Dish;
import com.gongchuang.dto.DishDto;
import com.gongchuang.service.CategoryService;
import com.gongchuang.service.DishService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜品管理
 */
@Tag(name = "菜品管理")
@RestController
@Slf4j
@RequestMapping("/dish")
public class DishController {
    @Autowired
    private DishService dishService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 保存菜品（两个表，菜品表【dish】;菜品口味表【dish_flavor】）
     *
     * @param dishDto
     * @return
     */
    @Operation(summary = "保存菜品")
    @PostMapping
    public R<String> addDish(@RequestBody DishDto dishDto) {
        log.info("菜品：{}", dishDto);
        dishService.saveDishWihtFlavor(dishDto);

        // 删除redis缓存中对应的数据
        // 方案1：删除所有分类的菜品数据
//        Set keys = redisTemplate.keys("dish_setmeal_*");
//        redisTemplate.delete(keys);

        // 方案2：删除具体分类的菜品数据
        String key = "dish_setmeal_" + dishDto.getCategoryId() + "_1";
        redisTemplate.delete(key);
        return R.success("保存菜品成功！！！");
    }

    /**
     * 分页查询
     *
     * @param page
     * @param pageSize
     * @param name
     * @return
     */
    @Operation(summary = "菜品分页查询")
    @GetMapping("/page")
    public R<Page<DishDto>> page(int page, int pageSize, String name) {
        log.info("分页数据：" + page + "," + pageSize + "," + name);
        Page<Dish> pageInfo = new Page(page, pageSize);
        // 新的
        Page<DishDto> newPageInfo = new Page(page, pageSize);

        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(name != null, Dish::getName, name);
        queryWrapper.orderByDesc(Dish::getUpdateTime);
        dishService.page(pageInfo, queryWrapper);
        // 除了records拷贝
        BeanUtils.copyProperties(pageInfo, newPageInfo, "records");

        // 从category表查categoryName
        List<Dish> records = pageInfo.getRecords();
        // 包含分类名称的List
        List<DishDto> dishDtos = records.stream().map(item -> {
            DishDto dishDto = new DishDto();
            // 拷贝模型
            BeanUtils.copyProperties(item, dishDto);
            // 获取分类id
            Long categoryId = item.getCategoryId();
            // 查询，获取分类对象
            Category category = categoryService.getById(categoryId);
            if (category != null) {
                // 获取分类名
                String categoryName = category.getName();
                dishDto.setCategoryName(categoryName);
            }
            return dishDto;
        }).collect(Collectors.toList());
        // 设置组装的records
        newPageInfo.setRecords(dishDtos);

        return R.success(newPageInfo);
    }

    /**
     * 菜品详情
     *
     * @param id
     * @return
     */
    @Operation(summary = "菜品详情")
    @GetMapping("/{id}")
    public R<DishDto> getDishById(@PathVariable Long id) {
        DishDto dishDto = dishService.getDishDtoById(id);
        return R.success(dishDto);
    }

    /**
     * 修改菜品
     *
     * @param dishDto
     * @return
     */
    @Operation(summary = "修改菜品")
    @PutMapping
    public R<String> updateDish(@RequestBody DishDto dishDto) {
        dishService.updateDishDto(dishDto);

        // 删除redis缓存中对应的数据
        // 方案1：删除所有分类的菜品数据
//        Set keys = redisTemplate.keys("dish_setmeal_*");
//        redisTemplate.delete(keys);

        // 方案2：删除具体分类的菜品数据
        String key = "dish_setmeal_" + dishDto.getCategoryId() + "_1";
        redisTemplate.delete(key);
        return R.success("菜品修改成功！！！");
    }

    /**
     * 根据菜品分类获取菜品
     *
     * @param dish
     * @return
     */
    @Operation(summary = "根据菜品分类获取菜品")
    @GetMapping("/list")
    public R<List<Dish>> listDish(String categoryId) {
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(categoryId != null, Dish::getCategoryId, categoryId);
        List<Dish> dishs = dishService.list(queryWrapper);
        return R.success(dishs);
    }


    /**
     * 删除，批量删除菜品
     * @param ids
     * @return
     */
    @Operation(summary = "删除，批量删除菜品")
    @DeleteMapping
    public R<String> deleteDish(String ids) {
        Collection<String> idList = Arrays.asList(ids.split(","));
        dishService.removeBatchByIds(idList);

        // 删除redis缓存中对应的数据
        // 删除所有分类的菜品数据
        Set keys = redisTemplate.keys("dish_setmeal_*");
        redisTemplate.delete(keys);


        return R.success("删除成功");
    }

    /**
     * 批量起售和停售
     * @param status
     * @param ids
     * @return
     */
    @Operation(summary = "批量起售和停售")
    @PostMapping("/status/{status}")
    public R<String> openOrCloseDish(@PathVariable String status, String ids) {
        log.info("状态是：{}", status);
        log.info("ids是：{}", ids);
        Collection<String> idList = Arrays.asList(ids.split(","));
        // 起售或者停售，根据id
        // 先查，再更新
        List<Dish> dishes = dishService.listByIds(idList);
        List<Dish> newDishes = dishes.stream().map(dish ->{
            Dish newDishDto = new Dish();
            BeanUtils.copyProperties(dish, newDishDto);
            newDishDto.setStatus(Integer.parseInt(status));
            return newDishDto;
        }).collect(Collectors.toList());
        dishService.updateBatchById(newDishes);

        // 删除redis缓存中对应的数据
        // 删除所有分类的菜品数据
        Set keys = redisTemplate.keys("dish_setmeal_*");
        redisTemplate.delete(keys);
        return R.success(status == "0"?"停售成功" : "起售成功");
    }
}
