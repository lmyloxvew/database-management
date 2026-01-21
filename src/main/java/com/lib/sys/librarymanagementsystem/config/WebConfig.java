package com.lib.sys.librarymanagementsystem.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                // 拦截所有 /api/** 下的请求
                .addPathPatterns("/api/**")
                // 排除登录接口
                .excludePathPatterns("/api/login")
                // 排除获取当前用户状态接口
                .excludePathPatterns("/api/me")
                // 排除静态资源
                .excludePathPatterns("/login.html", "/index.html", "/styles.css", "/app.js");
    }
}