package com.gongchuang.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 判断某个时间是否在时间段中 yyyy-MM-dd HH:mm:ss
 */
public class TimeCheckUtils {
    public static boolean isContainTheTime(String beginTime, String endTime, String time) {
        // 定义时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 开始时间和结束时间
        LocalDateTime startTime = LocalDateTime.parse(beginTime, formatter);
        LocalDateTime overTime = LocalDateTime.parse(endTime, formatter);
        // 待判断时间
        LocalDateTime checkTime = LocalDateTime.parse(time, formatter);
        // 判断是否在区间内（包含边界）
        boolean isInRange = !checkTime.isBefore(startTime) && !checkTime.isAfter(overTime);
        System.out.println("时间是否在范围内（包含边界）？ " + isInRange);
        return isInRange;
    }
}
