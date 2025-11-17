package com.gongchuang.domain;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分类管理，实体类
 */
@Data
public class Category {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String name;

    private String type;

    private String sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime; // 驼峰，yml对MP进行配置

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(fill = FieldFill.INSERT)
    private Long createUser;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Long updateUser;
}
