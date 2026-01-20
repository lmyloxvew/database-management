package com.lib.sys.librarymanagementsystem.service;

import com.lib.sys.librarymanagementsystem.entity.Book;
import com.lib.sys.librarymanagementsystem.entity.Loan;

import java.util.List;

public interface LibraryService {
    List<Book> getBookList();
    void borrowBook(Long bookId, Long userId);
    void returnBook(Long LoanId);
    List<Loan> getUserLoans(Long userId);
}

