package com.book.management.service;

import com.book.management.vo.BorrowRankVO;
import com.book.management.vo.BorrowTrendVO;
import com.book.management.vo.CategoryStatsVO;
import com.book.management.vo.OverdueStatsVO;
import com.book.management.vo.PopularBookVO;

import java.util.List;
import java.util.Map;

public interface StatsService {
    List<BorrowRankVO> getBookBorrowRank(Integer limit);
    List<BorrowRankVO> getUserBorrowRank(Integer limit);
    OverdueStatsVO getOverdueStats();
    List<PopularBookVO> getPopularBooks(Integer limit);
    List<CategoryStatsVO> getCategoryStats();
    List<BorrowTrendVO> getBorrowTrend(Integer days);
    Map<String, Object> getOverview();
}
