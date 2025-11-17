package com.gongchuang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.gongchuang.common.BaseContext;
import com.gongchuang.common.R;
import com.gongchuang.domain.AddressBook;
import com.gongchuang.service.AddressBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.Array;
import java.util.Arrays;
import java.util.List;


@Tag(name="移动端地址")
@RestController
@Slf4j
@RequestMapping("/addressBook")
public class AddressBookController {
    @Autowired
    private AddressBookService addressBookService;

    /**
     * 新增地址
     * @param addressBook
     * @return
     */
    @Operation(summary = "新增地址")
    @PostMapping
    public R<AddressBook> add(@RequestBody AddressBook addressBook){
        // 地址和用户对应，设置userId
        addressBook.setUserId(BaseContext.getContext());
        // 新增
        addressBookService.save(addressBook);
        return R.success(addressBook);

    }

    /**
     * 地址列表
     * @return
     */
    @Operation(summary = "地址列表")
    @GetMapping("/list")
    public R<List<AddressBook>> list(){
        LambdaQueryWrapper<AddressBook> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AddressBook::getUserId, BaseContext.getContext());
        // 降序，设置默认地址，在顶部
        queryWrapper.orderByDesc(AddressBook::getUpdateTime);
        List<AddressBook> list = addressBookService.list(queryWrapper);
        return R.success(list);
    }

    /**
     * 设置默认地址
     * @param addressBook
     * @return
     */
    @Operation(summary = "设置默认地址")
    @PutMapping("/default")
    public R<String> defaultSet(@RequestBody AddressBook addressBook){
        addressBook.setUserId(BaseContext.getContext());
        log.info("默认地址是：{}",addressBook.toString());
        // 默认地址只能有一个
        // 先将所有的地址设置为非默认
        LambdaUpdateWrapper<AddressBook> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(AddressBook::getUserId, BaseContext.getContext());
        updateWrapper.set(AddressBook::getIsDefault,0);
        addressBookService.update(updateWrapper);

        // 将前端传来的地址设置为默认的
        addressBook.setIsDefault(1);
        addressBookService.updateById(addressBook);
        return R.success("默认地址设置成功！");
    }

    /**
     * 获取默认收货地址
     * @return
     */
    @Operation(summary = "获取默认收货地址")
    @GetMapping("/default")
    public R<AddressBook> getDefault(){
        LambdaQueryWrapper<AddressBook> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AddressBook::getIsDefault,1);
        AddressBook addressBook = addressBookService.getOne(queryWrapper);
        return R.success(addressBook);
    }

    /**
     * 根据地址id获取地址详情
     * @param id
     * @return
     */
    @Operation(summary = "根据地址id获取地址详情")
    @GetMapping("/{id}")
    public R<AddressBook> getAddressBookById(@PathVariable Long id){
        return R.success(addressBookService.getById(id));
    }

    /**
     * 删除地址，根据地址id
     * @param ids
     * @return
     */
    @Operation(summary = "删除地址，根据地址id")
    @DeleteMapping
    public R<String> deleteByIds(String ids){
        List<String> idsList = Arrays.asList(ids.split(","));
        addressBookService.removeByIds(idsList);
        return R.success("地址删除成功！！！");
    }

    /**
     * 修改地址，根据id
     * @param addressBook
     * @return
     */
    @Operation(summary = "修改地址，根据id")
    @PutMapping
    public R<String> updateById(@RequestBody AddressBook addressBook){
        addressBookService.updateById(addressBook);
        return R.success("地址修改成功！！！");
    }



}
