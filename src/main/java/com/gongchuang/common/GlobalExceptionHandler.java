package com.gongchuang.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLIntegrityConstraintViolationException;

/**
 *
 *  全局异常捕捉
 *
 */
@ControllerAdvice(annotations = {Controller.class, RestController.class})
@Slf4j
@ResponseBody
public class GlobalExceptionHandler {

    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public R<String>exceptionHandler(SQLIntegrityConstraintViolationException e) {
        log.error(e.getMessage());
        if (e.getMessage().contains("Duplicate entry")) {
            String[] splitArray = e.getMessage().split(" ");
            return R.error(splitArray[2]+"已经存在，啊哈哈！！！");
        }
        return R.error("未知错误");
    }

    /**
     * 自定义业务异常
     * @param e
     * @return
     */
    @ExceptionHandler(CustomException.class)
    public R<String>exceptionHandler(CustomException e) {
        return R.error(e.getMessage());
    }
}
