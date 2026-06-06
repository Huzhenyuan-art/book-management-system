package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.entity.Book;
import com.book.management.enums.BorrowStatus;
import com.book.management.service.BookService;
import com.book.management.vo.BookRecommendVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/page")
    public Result<Page<Book>> getPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String publisher,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer stockMin,
            @RequestParam(required = false) Integer stockMax,
            @RequestParam(required = false) LocalDate publishDateStart,
            @RequestParam(required = false) LocalDate publishDateEnd,
            @RequestParam(required = false) String sortField,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        try {
            Page<Book> page = bookService.getPage(current, size, keyword, title, author, publisher, isbn,
                    categoryId, stockMin, stockMax, publishDateStart, publishDateEnd, sortField, sortOrder);
            return Result.success(page);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/validate-isbn")
    public Result<Map<String, Object>> validateIsbn(@RequestParam String isbn) {
        try {
            Map<String, Object> result = bookService.validateIsbn(isbn);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/generate-barcode")
    public Result<Map<String, String>> generateBarcode() {
        try {
            Map<String, String> result = bookService.generateBarcode();
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<Void> save(@Valid @RequestBody Book book) {
        try {
            bookService.save(book);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Void> update(@Valid @RequestBody Book book) {
        try {
            bookService.update(book);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            bookService.delete(id);
            return Result.success();
        } catch (IllegalArgumentException e) {
            String message = e.getMessage();
            if (message.contains("借阅记录") && message.contains("无法删除")) {
                message = "该图书已有" + BorrowStatus.BORROWED.getDescription() + "记录，无法删除";
            }
            return Result.error(message);
        }
    }

    @GetMapping("/{id}")
    public Result<Book> getById(@PathVariable Long id) {
        try {
            Book book = bookService.getById(id);
            return Result.success(book);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/export")
    public void exportBooks(HttpServletResponse response,
                            @RequestParam(required = false) String keyword,
                            @RequestParam(required = false) String title,
                            @RequestParam(required = false) String author,
                            @RequestParam(required = false) String publisher,
                            @RequestParam(required = false) String isbn,
                            @RequestParam(required = false) Long categoryId,
                            @RequestParam(required = false) Integer stockMin,
                            @RequestParam(required = false) Integer stockMax,
                            @RequestParam(required = false) LocalDate publishDateStart,
                            @RequestParam(required = false) LocalDate publishDateEnd) throws IOException {
        bookService.exportBooks(response, keyword, title, author, publisher, isbn, categoryId,
                stockMin, stockMax, publishDateStart, publishDateEnd);
    }

    @GetMapping("/{id}/recommendations")
    public Result<List<BookRecommendVO>> getRecommendations(
            @PathVariable Long id,
            @RequestParam(defaultValue = "6") Integer limit,
            @RequestParam(required = false) String historyIds) {
        try {
            List<BookRecommendVO> recommendations = bookService.getRecommendations(id, limit, historyIds);
            return Result.success(recommendations);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/import")
    public Result<Map<String, Object>> importBooks(@RequestParam("file") MultipartFile file) {
        try {
            Map<String, Object> result = bookService.importBooks(file);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
