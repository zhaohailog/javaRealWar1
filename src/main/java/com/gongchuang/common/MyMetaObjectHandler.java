package com.gongchuang.common;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 自定义的元数据对象处理器
 * 用来处理给前端数据统一处理
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {
    /**
     * 新增
     * @param metaObject
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // 公共数据自动填充
        metaObject.setValue("createTime",  LocalDateTime.now());
        metaObject.setValue("updateTime",  LocalDateTime.now());
        metaObject.setValue("createUser",  BaseContext.getContext());
        metaObject.setValue("updateUser",  BaseContext.getContext());
    }

    /**
     * 更新
     * @param metaObject
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        metaObject.setValue("updateTime",  LocalDateTime.now());
        metaObject.setValue("updateUser",  BaseContext.getContext());
    }
}
