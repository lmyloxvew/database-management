package com.lib.sys.librarymanagementsystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("loan")
public class Loan {
    @TableId(type = IdType.AUTO)
    private Long loanId;
    private Long copyId;
    private Long userId;
    private LocalDateTime loanDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private String status; // ongoing, returned

    // 连表查询辅助字段
    @TableField(exist = false)
    private String bookTitle;
}