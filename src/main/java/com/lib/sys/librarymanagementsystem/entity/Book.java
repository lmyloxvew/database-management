package com.lib.sys.librarymanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("book")
public class Book {
    @TableId(type = IdType.AUTO)
    private Long bookId;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private LocalDate publishDate;
    private Long categoryId;

    // 非数据库字段，用于前端展示分类名
    @TableField(exist = false)
    private String categoryName;
    // 非数据库字段，用于前端展示库存
    @TableField(exist = false)
    private Long availableStock;
}