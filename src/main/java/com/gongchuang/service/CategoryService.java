package com.gongchuang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gongchuang.domain.Category;

public interface CategoryService extends IService<Category> {

    // 自定义删除接口，根据id
    public void customRemoveById(String id);
}
