package com.lib.sys.librarymanagementsystem.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lib.sys.librarymanagementsystem.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        Object user = session.getAttribute("user");

        if (user != null) {
            // 已登录，放行
            return true;
        }

        // 未登录，拦截并返回 JSON 数据
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        Result result = Result.error("未登录，请先登录");

        // 将对象转为 JSON 字符串
        String json = new ObjectMapper().writeValueAsString(result);
        out.write(json);
        out.flush();
        out.close();

        return false;
    }
}