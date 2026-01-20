package com.lib.sys.librarymanagementsystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lib.sys.librarymanagementsystem.entity.Book;
import com.lib.sys.librarymanagementsystem.entity.BookCopy;
import com.lib.sys.librarymanagementsystem.entity.Category;
import com.lib.sys.librarymanagementsystem.entity.Loan;
import com.lib.sys.librarymanagementsystem.mapper.BookCopyMapper;
import com.lib.sys.librarymanagementsystem.mapper.BookMapper;
import com.lib.sys.librarymanagementsystem.mapper.CategoryMapper;
import com.lib.sys.librarymanagementsystem.mapper.LoanMapper;
import com.lib.sys.librarymanagementsystem.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LibraryServiceImpl implements LibraryService {

    @Autowired private BookMapper bookMapper;
    @Autowired private BookCopyMapper bookCopyMapper;
    @Autowired private LoanMapper loanMapper;
    @Autowired private CategoryMapper categoryMapper;

    /**
     * 查询图书列表（包含分类名和库存数）
     */
    public List<Book> getBookList() {
        List<Book> books = bookMapper.selectList(null);
        for (Book book : books) {
            // 1. 填充分类名
            Category cat = categoryMapper.selectById(book.getCategoryId());
            if (cat != null) book.setCategoryName(cat.getName());

            // 2. 统计可借库存
            Long count = bookCopyMapper.selectCount(new QueryWrapper<BookCopy>()
                    .eq("book_id", book.getBookId())
                    .eq("status", "available"));
            book.setAvailableStock(count);
        }
        return books;
    }

    /**
     * 借书
     */
    @Transactional(rollbackFor = Exception.class)
    public void borrowBook(Long bookId, Long userId) {
        // 1. 锁定并获取一本可用的副本
        BookCopy copy = bookCopyMapper.selectOne(new QueryWrapper<BookCopy>()
                .eq("book_id", bookId)
                .eq("status", "available")
                .last("LIMIT 1"));

        if (copy == null) {
            throw new RuntimeException("抱歉，该书暂时没有可借副本！");
        }

        // 2. 创建借阅记录
        Loan loan = new Loan();
        loan.setCopyId(copy.getCopyId());
        loan.setUserId(userId);
        loan.setLoanDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusDays(14)); // 借14天
        loan.setStatus("ongoing");
        loanMapper.insert(loan);

        // 3. 更新副本状态
        copy.setStatus("borrowed");
        bookCopyMapper.updateById(copy);
    }

    /**
     * 还书
     */
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long loanId) {
        Loan loan = loanMapper.selectById(loanId);
        if (loan == null || "returned".equals(loan.getStatus())) {
            throw new RuntimeException("记录无效或已归还");
        }

        // 1. 更新借阅记录
        loan.setStatus("returned");
        loan.setReturnDate(LocalDateTime.now());
        loanMapper.updateById(loan);

        // 2. 释放副本
        BookCopy copy = bookCopyMapper.selectById(loan.getCopyId());
        copy.setStatus("available");
        bookCopyMapper.updateById(copy);
    }

    /**
     * 获取某用户的借阅列表
     */
    public List<Loan> getUserLoans(Long userId) {
        // 查出该用户所有未还记录
        List<Loan> loans = loanMapper.selectList(new QueryWrapper<Loan>()
                .eq("user_id", userId)
                .eq("status", "ongoing")
                .orderByDesc("loan_date"));

        // 填充书名 (User -> Loan -> Copy -> Book)
        for (Loan loan : loans) {
            BookCopy copy = bookCopyMapper.selectById(loan.getCopyId());
            if (copy != null) {
                Book book = bookMapper.selectById(copy.getBookId());
                if (book != null) {
                    loan.setBookTitle(book.getTitle());
                }
            }
        }
        return loans;
    }
}