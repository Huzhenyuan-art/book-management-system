package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.entity.BorrowRecord;
import com.book.management.enums.BorrowStatus;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.BorrowRecordMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.StatsService;
import com.book.management.vo.BorrowRankVO;
import com.book.management.vo.BorrowTrendVO;
import com.book.management.vo.CategoryStatsVO;
import com.book.management.vo.OverdueStatsVO;
import com.book.management.vo.PopularBookVO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    public StatsServiceImpl(BorrowRecordMapper borrowRecordMapper, BookMapper bookMapper, UserMapper userMapper) {
        this.borrowRecordMapper = borrowRecordMapper;
        this.bookMapper = bookMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<BorrowRankVO> getBookBorrowRank(Integer limit) {
        return borrowRecordMapper.getBookBorrowRank(limit);
    }

    @Override
    public List<BorrowRankVO> getUserBorrowRank(Integer limit) {
        return borrowRecordMapper.getUserBorrowRank(limit);
    }

    @Override
    public OverdueStatsVO getOverdueStats() {
        OverdueStatsVO vo = new OverdueStatsVO();

        Long totalBorrow = borrowRecordMapper.selectCount(null);
        Long statusOverdue = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getStatus, BorrowStatus.OVERDUE.getCode()));
        Long currentOverdue = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>()
                        .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode())
                        .lt(BorrowRecord::getBorrowTime,
                                java.time.LocalDateTime.now().minusDays(30)));

        vo.setTotalOverdue(statusOverdue + currentOverdue);
        vo.setReturnedOverdue(statusOverdue);
        vo.setCurrentOverdue(currentOverdue);

        if (totalBorrow > 0) {
            vo.setOverdueRate(Math.round((double) (statusOverdue + currentOverdue) / totalBorrow * 10000) / 100.0);
        } else {
            vo.setOverdueRate(0.0);
        }

        return vo;
    }

    @Override
    public List<PopularBookVO> getPopularBooks(Integer limit) {
        return borrowRecordMapper.getPopularBooks(limit);
    }

    @Override
    public List<CategoryStatsVO> getCategoryStats() {
        List<CategoryStatsVO> stats = borrowRecordMapper.getCategoryStats();
        for (CategoryStatsVO vo : stats) {
            int totalStock = vo.getTotalStock() != null ? vo.getTotalStock() : 0;
            int activeBorrow = vo.getActiveBorrowCount() != null ? vo.getActiveBorrowCount() : 0;
            vo.setAvailableStock(Math.max(0, totalStock - activeBorrow));
        }
        return stats;
    }

    @Override
    public List<BorrowTrendVO> getBorrowTrend(Integer days) {
        return borrowRecordMapper.getBorrowTrend(days);
    }

    @Override
    public Map<String, Object> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("bookCount", bookMapper.selectCount(null));
        stats.put("userCount", userMapper.selectCount(null));
        stats.put("borrowCount", borrowRecordMapper.selectCount(null));
        stats.put("activeBorrowCount", borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode())));
        return stats;
    }
}
