package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.ReviewDTO;
import com.book.management.entity.BorrowRecord;
import com.book.management.vo.OverdueRecordVO;

import java.util.List;
import java.util.Map;

public interface BorrowService {
    void checkout(Long bookId);

    void returnBook(Long recordId);

    void renewBook(Long recordId);

    Page<OverdueRecordVO> getOverdueRecords(Integer current, Integer size,
                                            Long userId, Integer minOverdueDays);

    Map<String, Object> getOverdueCount();

    List<BorrowRecord> getExpiringRecords(Integer days);

    Page<BorrowRecord> getPage(Integer current, Integer size);

    void review(Long recordId, ReviewDTO reviewDTO);

    List<BorrowRecord> getBookReviews(Long bookId);
}
