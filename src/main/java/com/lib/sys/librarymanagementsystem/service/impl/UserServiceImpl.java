package com.lib.sys.librarymanagementsystem.service.impl;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lib.sys.librarymanagementsystem.entity.AppUser;
import com.lib.sys.librarymanagementsystem.mapper.AppUserMapper;
import com.lib.sys.librarymanagementsystem.service.UserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<AppUserMapper, AppUser> implements UserService {
}
