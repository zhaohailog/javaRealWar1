package com.gongchuang.common;

/**
 *  自定义业务异常管理类
 */
public class CustomException extends RuntimeException {
    public CustomException(String message) {
       super(message);
    }
}
