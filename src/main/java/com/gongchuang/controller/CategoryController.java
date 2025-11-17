package com.gongchuang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gongchuang.common.R;
import com.gongchuang.domain.Category;
import com.gongchuang.domain.Dish;
import com.gongchuang.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "菜品分类")
@RestController
@Slf4j
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 添加分类
     * @param category
     * @return
     */
    @Operation(summary = "添加分类")
    @PostMapping
    public R<String> addCategory(@RequestBody Category category) {
        categoryService.save(category);
        return R.success("分类添加成功！");
    }

    /**
     * 分页查询
     * @param page
     * @param pageSize
     * @return
     */
    @Operation(summary = "分页查询", description = "利用MyBatis-Plus的分页插件，数据库分页查询")
    @GetMapping("/page")
    public R<Page> page(int page,int pageSize){
        Page<Category> categoryPage = new Page<>(page,pageSize);
        // 条件构造器
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        // 排序
        wrapper.orderByDesc(Category::getSort);
        // 查询
        categoryService.page(categoryPage, wrapper);
        return R.success(categoryPage);
    }

    /**
     * 删除(如果关联了，不能删除。需要查询别的表的数据判断)
     * @param id
     * @return
     */
    @Operation(summary = "删除(如果关联了，不能删除。需要查询别的表的数据判断)")
    @DeleteMapping
    public R<String> delete(String id) {
        log.info("删除：" + id);
        categoryService.customRemoveById(id);
        return R.success("删除成功！");
    }

    /**
     * 修改
     * @param category
     * @return
     */
    @Operation(summary = "修改")
    @PutMapping
    public R<String> updateCategory(@RequestBody Category category) {
        categoryService.updateById(category);
        return R.success("修改成功！！！");
    }

    /**
     *
     * 根据type查询菜品分类
     * @return
     */
    @Operation(summary = "根据type查询菜品分类")
    @GetMapping("/list")
    public R<List<Category>> list(Category category) {
        log.info("类型是：" + category.toString());
        // 创建条件查询构造器
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(category.getType() != null,Category::getType,category.getType());
        // 排序构造器(sort升序，updateTime降序)
        wrapper.orderByAsc(Category::getSort).orderByDesc(Category::getUpdateTime);
        List<Category> list = categoryService.list(wrapper);
        return R.success(list);

    }
}
