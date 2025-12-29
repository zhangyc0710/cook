package com.xhermit.xorder.config;

import com.xhermit.xorder.interceptor.TokenInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置：注册Token拦截器，指定拦截/放行路径
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Autowired
    private TokenInterceptor tokenInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenInterceptor)
                // 拦截所有接口
                .addPathPatterns("/**")
                // 放行的接口（无需Token）
                .excludePathPatterns(
                        "/user/login",        // 登录接口
                        "/user/merchant/login",
                        "/user/register",     // 注册接口
                        "/user/merchant/register",
                        "/doc.html",          // Swagger文档
                        "/webjars/**",        // Swagger静态资源
                        "/v3/api-docs/**",    // Swagger接口文档
                        "/actuator/health",   // 健康检查
                        "/favicon.ico",       // 图标
                        "/comment/pageQuery", //分页查询某菜品评论
                        "/dish/pageQuery",    //分页查询菜品
                        "/dish/{dishId}"      //查询菜品详情
                );
    }
}