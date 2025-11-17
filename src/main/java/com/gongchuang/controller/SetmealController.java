package com.gongchuang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gongchuang.common.R;
import com.gongchuang.domain.*;
import com.gongchuang.dto.DishDto;
import com.gongchuang.dto.SetmealDto;
import com.gongchuang.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 套餐
 */
@Tag(name = "套餐")
@RestController
@RequestMapping("/setmeal")
@Slf4j
public class SetmealController {
    @Autowired
    private SetmealService setmealService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private DishService dishService;

    @Autowired
    private DishFlavorService dishFlavorService;
    @Autowired
    private SetmealDishService setmealDishService;

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     * 套餐添加
     *
     * @param setmealDto
     * @return
     */
    @Operation(summary = "套餐添加")
    @PostMapping
    @CacheEvict(value = "setmealCache", allEntries = true)
    public R<String> addSetmeal(@RequestBody SetmealDto setmealDto) {
        log.info("addSetmeal套餐: {}", setmealDto);
        setmealService.saveSetmealWithDish(setmealDto);
        return R.success("添加成功！！！");
    }

    /**
     * 分页查询，套餐
     *
     * @param page
     * @param pageSize
     * @param name
     * @return
     */
    @Operation(summary = "分页查询套餐")
    @GetMapping("/page")
    public R<Page> pageSetmeal(int page, int pageSize, String name) {
        Page<Setmeal> pageSetmeal = new Page<>(page, pageSize);
        LambdaQueryWrapper<Setmeal> queryWrapper = new LambdaQueryWrapper<>();
        // 搜索
        queryWrapper.like(name != null, Setmeal::getName, name);
        // 排序
        queryWrapper.orderByDesc(Setmeal::getUpdateTime);
        setmealService.page(pageSetmeal, queryWrapper);

        // 处理分类名称。通过分类id查表，再装配
        Page<SetmealDto> dtoPage = new Page<>(page, pageSize);
        BeanUtils.copyProperties(pageSetmeal, dtoPage, "records");

        List<Setmeal> records = pageSetmeal.getRecords();
        List<SetmealDto> dtoRecords = records.stream().map(item -> {
            SetmealDto setmealDto = new SetmealDto();
            BeanUtils.copyProperties(item, setmealDto);
            // 根据categoryId查询，得到category
            Category category = categoryService.getById(item.getCategoryId());
            // 给dto设置分类名
            setmealDto.setCategoryName(category.getName());
            return setmealDto;
        }).collect(Collectors.toList());
        dtoPage.setRecords(dtoRecords);
        return R.success(dtoPage);
    }

    /**
     * 单个删除，批量删除套餐
     *
     * @param ids
     * @return
     */
    @Operation(summary = "批量删除套餐")
    @DeleteMapping
    @CacheEvict(value = "setmealCache", allEntries = true)
    public R<String> deleteSetmeal(@RequestParam List<Long> ids) {
        log.info("删除的ids:" + ids);
        setmealService.deleteSetmealWithDish(ids);
        return R.success("删除套餐成功！！！！");
    }

    /**
     * 查询分类对应菜品列表
     *
     * @param dish
     * @return
     */
    @Operation(summary = "分类对应菜品列表")
    @GetMapping("/list")
    @Cacheable(value = "setmealCatch", key = "#dish.categoryId + '_' + #dish.status")
    public R list(Dish dish) {

        // 组装redis的key
//        String key = "dish_setmeal_" + dish.getCategoryId() + "_" + dish.getStatus();
//        // 先从redis中查，查到就返回
//        Object redisValue = redisTemplate.opsForValue().get(key);// 查到就返回
//        if (redisValue != null) {
//            log.info("菜品或者套餐从redis中获取:{}", redisValue);
//            return R.success(redisValue);
//        }

        // 查不到就查sql数据库
        Long categoryId = dish.getCategoryId();
        // 查菜品
        LambdaQueryWrapper<Dish> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Dish::getCategoryId, categoryId);
        queryWrapper.orderByDesc(Dish::getUpdateTime);
        queryWrapper.eq(Dish::getStatus, 1);

        List<Dish> list = dishService.list(queryWrapper);
        // 套餐和菜品都查！
        if (list.isEmpty()) {
            //菜品为空，查套餐,都没有，那就肯定为空
            LambdaQueryWrapper<Setmeal> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(Setmeal::getCategoryId, categoryId);
            queryWrapper1.orderByDesc(Setmeal::getUpdateTime);
            queryWrapper1.eq(Setmeal::getStatus, 1);
            List<Setmeal> setmeals = setmealService.list(queryWrapper1);
            // 从sql数据库中查到数据后缓存到redis中,超时时间为60分钟
//            redisTemplate.opsForValue().set(key, setmeals,60, TimeUnit.MINUTES);
            return R.success(setmeals);
        }
        // 查找关系表dish_flavor,得到对应的口味
        List<DishDto> dishDtoList = list.stream().map(item -> {
            DishDto dto = new DishDto();
            BeanUtils.copyProperties(item, dto);
            // dish表的id,用来在dish_flavor中查询
            Long id = item.getId();
            // 查询条件
            LambdaQueryWrapper<DishFlavor> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(DishFlavor::getDishId, id);
            queryWrapper1.orderByDesc(DishFlavor::getUpdateTime);
            List<DishFlavor> list1 = dishFlavorService.list(queryWrapper1);
            dto.setFlavors(list1);
            return dto;

        }).collect(Collectors.toList());
        // 从sql数据库中查到数据后缓存到redis中,超时时间为60分钟
//        redisTemplate.opsForValue().set(key, dishDtoList,60, TimeUnit.MINUTES);
        return R.success(dishDtoList);
    }

    /**
     * 套餐，停售或起售
     *
     * @param setmealDto
     * @return
     */
    @Operation(summary = "套餐，停售或起售")
    @PostMapping("/status/{status}")
    @CacheEvict(value = "setmealCache", allEntries = true)
    public R<String> updateSetmealStatus(@PathVariable Integer status, String ids) {
        log.info("套餐状态：status:" + status);
        log.info("套餐ids：status:" + ids);
        List<String> idList = Arrays.asList(ids.split(","));
        // 根据ids查询list
        List<Setmeal> setmeals = setmealService.listByIds(idList);
        // 遍历修改状态
        List<Setmeal> newSetmealList = setmeals.stream().map(setmeal -> {
            Setmeal newSetmeal = new Setmeal();
            BeanUtils.copyProperties(setmeal, newSetmeal);
            newSetmeal.setStatus(status);
            return newSetmeal;
        }).collect(Collectors.toList());
        setmealService.updateBatchById(newSetmealList);
        return R.success(status == 0 ? "停售成功！" : "起售成功！");
    }

    /**
     * 根据id查询套餐
     *
     * @param id
     * @return
     */
    @Operation(summary = "根据id查询套餐")
    @GetMapping("{id}")
    public R<Setmeal> getSetmealById(@PathVariable String id) {
        log.info("查询套餐id:" + id);
        SetmealDto setmealDto = setmealService.getSetmealDtoWithSetmealId(id);
        return R.success(setmealDto);
    }

    /**
     * 更新套餐
     *
     * @param setmealDto
     * @return
     */
    @Operation(summary = "更新套餐")
    @PutMapping
    @CacheEvict(value = "setmealCache", allEntries = true)
    public R<String> updateSetmealDish(@RequestBody SetmealDto setmealDto) {
        setmealService.updateSetmealWithSetmealDto(setmealDto);
        return R.success("更新成功！！！");
    }
}
