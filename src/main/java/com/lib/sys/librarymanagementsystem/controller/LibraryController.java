package com.lib.sys.librarymanagementsystem.controller;

import com.lib.sys.librarymanagementsystem.common.Result;
import com.lib.sys.librarymanagementsystem.entity.AppUser;
import com.lib.sys.librarymanagementsystem.entity.Book;
import com.lib.sys.librarymanagementsystem.service.LibraryService;
import jakarta.servlet.http.HttpSession;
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

    // 2. 借书
    @PostMapping("/borrow")
    public Result<String> borrow(@RequestParam Long bookId, HttpSession session) {
        AppUser user = (AppUser) session.getAttribute("user");
        if (user == null) {
            return Result.error("未登录，请先登录");
        }
        try {
            libraryService.borrowBook(bookId, user.getUserId());
            return Result.success("借阅成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 3. 我的借阅
    @GetMapping("/my-loans")
    public Result getMyLoans(HttpSession session) {
        AppUser user = (AppUser) session.getAttribute("user");
        if (user == null) return Result.error("未登录");

        // 使用 user.getId() 去查询该用户的借阅记录
        return Result.success(libraryService.getUserLoans(user.getUserId()));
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
