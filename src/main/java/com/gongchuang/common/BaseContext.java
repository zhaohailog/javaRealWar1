package com.gongchuang.common;

import java.util.Map;

/**
 * 自定义ThreadLocal的工具类
 * 处理session的id
 */
public class BaseContext {
    // ThreadLocal： Thread的局部变量
    // 保存session的id
    private static ThreadLocal<Long> context = new ThreadLocal<Long>();

    public static void setContext(Long context) {
        BaseContext.context.set(context);
    }

    public static Long getContext() {
        return context.get();
    }
}
