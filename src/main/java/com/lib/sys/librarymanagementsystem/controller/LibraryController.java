package com.lib.sys.librarymanagementsystem.controller;

import com.lib.sys.librarymanagementsystem.common.Result;
import com.lib.sys.librarymanagementsystem.entity.Book;
import com.lib.sys.librarymanagementsystem.entity.Loan;
import com.lib.sys.librarymanagementsystem.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    // 1. 图书列表
    @GetMapping("/books")
    public Result<List<Book>> listBooks() {
        return Result.success(libraryService.getBookList());
    }

    // 2. 借书 (模拟当前用户ID=2, Alice)
    @PostMapping("/borrow")
    public Result<String> borrow(@RequestParam Long bookId) {
        Long currentUserId = 2L; // 固定用户ID
        try {
            libraryService.borrowBook(bookId, currentUserId);
            return Result.success("借阅成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 3. 我的借阅
    @GetMapping("/my-loans")
    public Result<List<Loan>> myLoans() {
        Long currentUserId = 2L;
        return Result.success(libraryService.getUserLoans(currentUserId));
    }

    // 4. 还书
    @PostMapping("/return")
    public Result<String> returnBook(@RequestParam Long loanId) {
        try {
            libraryService.returnBook(loanId);
            return Result.success("归还成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

}
