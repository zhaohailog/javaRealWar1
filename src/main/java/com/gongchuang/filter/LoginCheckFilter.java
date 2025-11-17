package com.gongchuang.filter;


import com.alibaba.fastjson.JSON;
import com.gongchuang.common.BaseContext;
import com.gongchuang.common.R;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.AntPathMatcher;

import java.io.IOException;
// 登录拦截器
@Slf4j
@WebFilter(urlPatterns = "/*",filterName = "LoginCheckFilter")
public class LoginCheckFilter implements Filter {

    private static final AntPathMatcher antPathMatcher = new AntPathMatcher();
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        // 强转
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        // 获取URI
        String requestURI = request.getRequestURI();


        // 不需要拦截的（放行）
        // 静态资源 登录和退出接口
        String[] okUrls = new String[] {
              "/employee/login" , // 登录接口，放行
                "/employee/logout" , // 退出接口，放行
                "/common/**", // 上传下载接口，放行
                "/backend/**", // 后台管理系统的静态资源
                "/front/**", // 前端的静态资源
                "/user/sendMsg", // 用户验证码发送
                "/user/login", // 用户登录
                "/doc.html", // Swagger的接口文档
                "/doc.html/**",
                "/doc.html#/**",
                "/swagger-resources/**",
                "/swagger-ui.html",
                "/webjars/**",
                "/v3/api-docs/**",
                "/v3/api-docs"



        };

        boolean isCanGo = checkURI(okUrls, requestURI);
        // 拦截的URI和放行的对比，相等true,就放行【动态】
        if (isCanGo) {
            log.info("放行的路径是：：：" + requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // 判断是否登录（）一般是token的验证   这里用的是用户的id
        if (request.getSession().getAttribute("employee") != null) {
            // 获取session的id,保存到ThreadLocal中
            Long employeeId = (Long)request.getSession().getAttribute("employee");
            BaseContext.setContext(employeeId);

            log.info("后台登录,用户Id:" + employeeId);
            filterChain.doFilter(request, response);
            return;
        }

        // 判断是否登录（）一般是token的验证   这里用的是用户的id
        if (request.getSession().getAttribute("user") != null) {
            // 获取session的id,保存到ThreadLocal中
            Long userId = (Long)request.getSession().getAttribute("user");
            BaseContext.setContext(userId);
            log.info("移动端登录,用户Id:" + userId);
            filterChain.doFilter(request, response);
            return;
        }
        log.info("返回到登录界面");
        // 拦截，返回数据给前端（让前端控制页面跳转）
        response.getWriter().write(JSON.toJSONString(R.error("NOTLOGIN")));
        return;
    }

    /**
     * 检测是否匹配，匹配就放行 ==
     * @param urls
     * @param uri
     * @return
     */
    public boolean checkURI(String[] urls, String uri){
        for (String url : urls) {
            if (antPathMatcher.match(url, uri)) {
                return true;
            }
        }

        return false;
    }



}
