package com.gongchuang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gongchuang.common.R;
import com.gongchuang.domain.User;
import com.gongchuang.service.UserService;
import com.gongchuang.utils.SMSUtils;
import com.gongchuang.utils.ValidateCodeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 移动端： 验证码获取，登录
 */
@RestController
@Slf4j
@RequestMapping("/user")
@Tag(name = "移动端用户模块")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private RedisTemplate redisTemplate;

    /**
     * 验证码发送(移动端)
     *
     * @param user
     * @return
     */
    @PostMapping("/sendMsg")
    @Operation(summary = "验证码发送(移动端)")
    public R<String> sendMessage(@RequestBody User user, HttpServletRequest request) {

        // 判断是否有手机号
        if (user.getPhone() == null) {
            return R.error("验证码发送失败");
        }
        String phone = user.getPhone();
        // 有手机号，发送验证码
        String code = ValidateCodeUtils.generateValidateCode(4).toString();
        log.info("验证码是: {}", code);
        SMSUtils.sendMessage("海龙外卖", "", phone, code);
        // 手机号存到session,key是phone
        //request.getSession().setAttribute(phone, code);


        // 将验证码缓存到redis中，设置超时为5分钟
        redisTemplate.opsForValue().set(phone,code,5, TimeUnit.MINUTES);
        return R.success("验证码发送成功");
    }

    /**
     * 登录（移动端）
     *
     * @param map
     * @param request
     * @return
     */
    @Operation(summary = "移动端登录")
    @PostMapping("/login")
    public R<User> login(@RequestBody Map map, HttpServletRequest request) {
        log.info("登录数据：{}", map.toString());

        String phone = map.get("phone").toString();
        String code = map.get("code").toString();

        // 比对验证码（session中存储的，默认30分钟有效期，所以要判断null）
//        String sessionCode = (String) request.getSession().getAttribute(phone);

        // 从redis中获取验证码
        Object sessionCode =  redisTemplate.opsForValue().get(phone);
        if (sessionCode != null && code.equals(sessionCode)) {
            // 验证码通过
            // 当前用户是否存在表中，不存在就保存
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper();
            queryWrapper.eq(User::getPhone, phone);
            User user = userService.getOne(queryWrapper);
            if (user == null) {
                // 保存到表中
                user = new User();
                user.setPhone(phone);
                user.setStatus(1);
                user.setName(phone); // 防止空，异常
                userService.save(user);
            }
            // 保存到session（过滤器中用到，判断是否登录）
            request.getSession().setAttribute("user", user.getId());

            // 如果登录成功，redis中删除验证码对应的key
            redisTemplate.delete(phone);
            return R.success(user);
        }
        return R.error("验证码错误！");
    }

    /**
     * 移动端，退出登录
     * @param request
     * @return
     */
    @Operation(summary = "移动端退出登录")
    @PostMapping("/loginout")
    public R<String> logout(HttpServletRequest request) {
        long id = (long)request.getSession().getAttribute("user");
        User user = userService.getById(id);
        String phone = user.getPhone();
        // 删除session中保存的key为手机号和id
        request.getSession().removeAttribute("user");
        request.getSession().removeAttribute(phone);
        return R.success("退出登录成功！！");
    }
}
