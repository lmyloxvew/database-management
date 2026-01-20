package com.lib.sys.librarymanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 馆藏副本表
 */
@Data
@TableName("book_copy")
public class BookCopy {
    @TableId(type = IdType.AUTO)
    private Long copyId;
    private Long bookId;
    private String status; // available, borrowed, lost
}