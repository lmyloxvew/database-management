package com.lib.sys.librarymanagementsystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lib.sys.librarymanagementsystem.common.Result;
import com.lib.sys.librarymanagementsystem.dto.LoginRequest;
import com.lib.sys.librarymanagementsystem.entity.AppUser;
import com.lib.sys.librarymanagementsystem.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest request, HttpSession session) {
        // 1. 查询数据库校验用户
        AppUser user = userService.getOne(new LambdaQueryWrapper<AppUser>()
                .eq(AppUser::getUsername, request.getUsername())
                .eq(AppUser::getPasswordHash, request.getPassword()));

        if (user != null) {
            // 2. 登录成功，将用户信息存入 Session
            session.setAttribute("user", user);
            return Result.success(user);
        }
        return Result.error("用户名或密码错误");
    }

    @GetMapping("/me")
    public Result getCurrentUser(HttpSession session) {
        Object user = session.getAttribute("user");
        if (user == null) {
            return Result.error("未登录");
        }
        return Result.success(user);
    }
}