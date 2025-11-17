package com.gongchuang.dao;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gongchuang.domain.Employee;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理系统
 * 员工
 */
@Mapper
public interface EmployeeDao extends BaseMapper<Employee> {
}
