package com.book.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.management.entity.BorrowRecord;
import com.book.management.vo.BorrowRankVO;
import com.book.management.vo.BorrowTrendVO;
import com.book.management.vo.CategoryStatsVO;
import com.book.management.vo.PopularBookVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    @Select("SELECT b.id AS id, b.title AS name, COUNT(br.id) AS borrow_count " +
            "FROM borrow_record br " +
            "JOIN book b ON br.book_id = b.id " +
            "GROUP BY br.book_id, b.id, b.title " +
            "ORDER BY borrow_count DESC " +
            "LIMIT #{limit}")
    List<BorrowRankVO> getBookBorrowRank(@Param("limit") Integer limit);

    @Select("SELECT u.id AS id, u.nickname AS name, COUNT(br.id) AS borrow_count " +
            "FROM borrow_record br " +
            "JOIN user u ON br.user_id = u.id " +
            "GROUP BY br.user_id, u.id, u.nickname " +
            "ORDER BY borrow_count DESC " +
            "LIMIT #{limit}")
    List<BorrowRankVO> getUserBorrowRank(@Param("limit") Integer limit);

    @Select("SELECT b.id AS book_id, b.title AS title, b.author AS author, " +
            "c.name AS category_name, COUNT(br.id) AS borrow_count " +
            "FROM borrow_record br " +
            "JOIN book b ON br.book_id = b.id " +
            "JOIN category c ON b.category_id = c.id " +
            "GROUP BY br.book_id, b.id, b.title, b.author, c.name " +
            "ORDER BY borrow_count DESC " +
            "LIMIT #{limit}")
    List<PopularBookVO> getPopularBooks(@Param("limit") Integer limit);

    @Select("SELECT c.id AS category_id, c.name AS category_name, " +
            "(SELECT COUNT(*) FROM book b WHERE b.category_id = c.id) AS book_count, " +
            "(SELECT COALESCE(SUM(b.stock), 0) FROM book b WHERE b.category_id = c.id) AS total_stock, " +
            "(SELECT COUNT(*) FROM book b WHERE b.category_id = c.id AND b.stock = 0) AS out_of_stock_count, " +
            "(SELECT COUNT(*) FROM borrow_record br2 " +
            "    JOIN book b2 ON br2.book_id = b2.id " +
            "    WHERE b2.category_id = c.id AND br2.status = 0) AS active_borrow_count, " +
            "COUNT(br.id) AS borrow_count " +
            "FROM category c " +
            "LEFT JOIN book b ON b.category_id = c.id " +
            "LEFT JOIN borrow_record br ON br.book_id = b.id " +
            "GROUP BY c.id, c.name " +
            "ORDER BY borrow_count DESC")
    List<CategoryStatsVO> getCategoryStats();

    @Select("SELECT DATE(br.borrow_time) AS date, COUNT(*) AS count " +
            "FROM borrow_record br " +
            "WHERE br.borrow_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE(br.borrow_time) " +
            "ORDER BY date ASC")
    List<BorrowTrendVO> getBorrowTrend(@Param("days") Integer days);
}
