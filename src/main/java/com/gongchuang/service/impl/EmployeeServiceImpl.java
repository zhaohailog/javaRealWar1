package com.gongchuang.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gongchuang.domain.Employee;
import com.gongchuang.dao.EmployeeDao;
import com.gongchuang.service.EmployeeService;
import org.springframework.stereotype.Service;

/**
 *
 * 后台
 *
 * 员工
 */
@Service
public class EmployeeServiceImpl extends ServiceImpl<EmployeeDao, Employee> implements EmployeeService {
}
