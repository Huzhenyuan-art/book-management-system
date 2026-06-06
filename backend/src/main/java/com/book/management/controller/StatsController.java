package com.book.management.controller;

import com.book.management.common.Result;
import com.book.management.service.StatsService;
import com.book.management.vo.BorrowRankVO;
import com.book.management.vo.BorrowTrendVO;
import com.book.management.vo.CategoryStatsVO;
import com.book.management.vo.OverdueStatsVO;
import com.book.management.vo.PopularBookVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(statsService.getOverview());
    }

    @GetMapping("/borrow-rank/book")
    public Result<List<BorrowRankVO>> getBookBorrowRank(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statsService.getBookBorrowRank(limit));
    }

    @GetMapping("/borrow-rank/user")
    public Result<List<BorrowRankVO>> getUserBorrowRank(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statsService.getUserBorrowRank(limit));
    }

    @GetMapping("/overdue")
    public Result<OverdueStatsVO> getOverdueStats() {
        return Result.success(statsService.getOverdueStats());
    }

    @GetMapping("/popular-books")
    public Result<List<PopularBookVO>> getPopularBooks(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(statsService.getPopularBooks(limit));
    }

    @GetMapping("/category")
    public Result<List<CategoryStatsVO>> getCategoryStats() {
        return Result.success(statsService.getCategoryStats());
    }

    @GetMapping("/borrow-trend")
    public Result<List<BorrowTrendVO>> getBorrowTrend(
            @RequestParam(defaultValue = "30") Integer days) {
        return Result.success(statsService.getBorrowTrend(days));
    }
}
