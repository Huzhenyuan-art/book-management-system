package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.dto.ReviewDTO;
import com.book.management.entity.BorrowRecord;
import com.book.management.service.BorrowService;
import com.book.management.vo.OverdueRecordVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrow")
public class BorrowController {

    private final BorrowService borrowService;

    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    @PostMapping("/checkout/{bookId}")
    public Result<Void> checkout(@PathVariable Long bookId) {
        try {
            borrowService.checkout(bookId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/return/{recordId}")
    public Result<Void> returnBook(@PathVariable Long recordId) {
        try {
            borrowService.returnBook(recordId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/renew/{recordId}")
    public Result<Void> renewBook(@PathVariable Long recordId) {
        try {
            borrowService.renewBook(recordId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/overdue")
    public Result<Page<OverdueRecordVO>> getOverdueRecords(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Integer minOverdueDays) {
        try {
            Page<OverdueRecordVO> result = borrowService.getOverdueRecords(current, size, userId, minOverdueDays);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/overdue/count")
    public Result<Map<String, Object>> getOverdueCount() {
        try {
            Map<String, Object> result = borrowService.getOverdueCount();
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/expiring")
    public Result<List<BorrowRecord>> getExpiringRecords(@RequestParam(defaultValue = "7") Integer days) {
        try {
            List<BorrowRecord> result = borrowService.getExpiringRecords(days);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/page")
    public Result<Page<BorrowRecord>> getPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            Page<BorrowRecord> result = borrowService.getPage(current, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/review/{recordId}")
    public Result<Void> review(@PathVariable Long recordId, @Valid @RequestBody ReviewDTO reviewDTO) {
        try {
            borrowService.review(recordId, reviewDTO);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/review/book/{bookId}")
    public Result<List<BorrowRecord>> getBookReviews(@PathVariable Long bookId) {
        try {
            List<BorrowRecord> result = borrowService.getBookReviews(bookId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
