package com.gongchuang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gongchuang.domain.Employee;
import com.gongchuang.common.R;
import com.gongchuang.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

/**
 * 后台
 * 员工
 */
@Tag(name = "管理台员工")
@RestController
@Slf4j
@RequestMapping("/employee")

public class EmployeeController {
    @Autowired
    private EmployeeService employeeService;

    // 登录
    @Operation(summary = "登录")
    @PostMapping("/login")
    /**
     * request: 用来将对应的用户的id存入session中，将来数据共享有用
     * @RequestBody： 前端传的数据格式为json
     */
    public R<Employee> login(HttpServletRequest request, @RequestBody Employee employee) {
        // 根据前端的用户名查询数据库，是否存在
        if (employee == null) {
           return R.error("登录失败");
        }
        // 判断用户名
        String username = employee.getUsername();
        if (username == null) {
           return R.error("登录失败");
        }
        // 获取密码，Md5加密
        String password = employee.getPassword();
        password = DigestUtils.md5DigestAsHex(password.getBytes());
        // 查询数据库
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, username);
        Employee empFromDataBase = employeeService.getOne(queryWrapper);
        if (empFromDataBase == null) {
           return R.error("登录失败");
        }
        // 数据库中存在这个用户，对比密码
        if (!empFromDataBase.getPassword().equals(password)) {
          return  R.error("密码错误");
        }

        // 是否被封禁
        if (empFromDataBase.getStatus() == 0) {
            return  R.error("账号已经被封禁,啊哈哈~");
        }
        // 账号密码都正确，id存入session
        request.getSession().setAttribute("employee", empFromDataBase.getId());
        return R.success(empFromDataBase);
    }

    /**
     * 退出登录
     * @param request
     * @return
     */
    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        // 清理session中的员工的id
        request.getSession().removeAttribute("employee");
        return R.success("退出成功！");
    }

    /**
     * 添加员工
     * @param request
     * @param employee
     * @return
     */
    @Operation(summary = "添加员工")
    @PostMapping
    public R<String> addEmployee(HttpServletRequest request, @RequestBody Employee employee) {
        // 给员工设置默认密码，MD5
        String firstPassword = "123456";
        employee.setPassword(DigestUtils.md5DigestAsHex(firstPassword.getBytes()));
        // 设置员工创建时间和更新时间
       // employee.setCreateTime(LocalDateTime.now());
       // employee.setUpdateTime(LocalDateTime.now());
        // 设置员工是谁创建的、谁更新的(强转为Long)
        Long employee1 = (Long)request.getSession().getAttribute("employee");
       // employee.setCreateUser(employee1);
      //  employee.setUpdateUser(employee1);
        // 保存数据库
        employeeService.save(employee);
        // 返回数据给前端
        return R.success("员工添加成功！！！！");
    }


    /**
     * 分页查询
     * @param page 页码
     * @param pageSize 每页数据条数
     * @param name 搜索字段
     * @return
     */
    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<Page> page(int page, int pageSize, String name) {
        log.info("前端参数：" +page +',' + pageSize +',' + name);
        // 创建分页对象
        Page<Employee> employeePage = new Page<>(page, pageSize);
        // 条件查询
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(!StringUtils.isEmpty(name),Employee::getUsername, name);
        // 排序，按照更新时间
        queryWrapper.orderByDesc(Employee::getUpdateTime);
        // 查询
        employeeService.page(employeePage, queryWrapper);
        return R.success(employeePage);
    }

    /**
     * 修改用户状态（是否禁用）
     * @param request  获取session的id
     * @param employee 前端json数据
     * @return 更新状态
     */
    @Operation(summary = "修改用户状态")
    @PutMapping
    public R<String> update(HttpServletRequest request, @RequestBody Employee employee) {
        // 设置更新时间
   //     employee.setUpdateTime(LocalDateTime.now());
    //    Long employeeId = (Long)request.getSession().getAttribute("employee");
        // 设置更新用户
     //   employee.setUpdateUser(employeeId);
        employeeService.updateById(employee);
        return R.success("员工状态更新成功！");
    }

    /**
     * 根据id查询
     * @param id
     * @return
     */
    @Operation(summary = "根据id查询员工")
    @GetMapping("/{id}")
    public R<Employee> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        return employee == null ? R.error("查询失败") : R.success(employee);
    }

}
