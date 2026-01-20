package com.lib.sys.librarymanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("category") // 对应数据库表 category
public class Category {
    @TableId(type = IdType.AUTO)
    private Long categoryId;
    private String name;     // 分类名称
}
