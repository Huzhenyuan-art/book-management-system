package com.book.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.Reservation;
import com.book.management.vo.ReservationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {

    @Select("SELECT r.id, r.user_id, u.username, u.nickname, " +
            "r.book_id, b.title AS book_title, b.isbn AS book_isbn, " +
            "b.author AS book_author, b.cover_url AS book_cover_url, " +
            "r.reserve_time, r.expire_time, r.borrow_time, r.cancel_time, " +
            "r.status, r.remark, r.create_time, r.update_time " +
            "FROM reservation r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "LEFT JOIN book b ON r.book_id = b.id " +
            "WHERE r.id = #{id}")
    ReservationVO getReservationDetail(@Param("id") Long id);

    @Select("SELECT r.id, r.user_id, u.username, u.nickname, " +
            "r.book_id, b.title AS book_title, b.isbn AS book_isbn, " +
            "b.author AS book_author, b.cover_url AS book_cover_url, " +
            "r.reserve_time, r.expire_time, r.borrow_time, r.cancel_time, " +
            "r.status, r.remark, r.create_time, r.update_time " +
            "FROM reservation r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "LEFT JOIN book b ON r.book_id = b.id " +
            "WHERE (r.user_id = #{userId} OR #{isAdmin} = true) " +
            "AND (#{status} IS NULL OR r.status = #{status}) " +
            "ORDER BY r.reserve_time DESC")
    Page<ReservationVO> getReservationPage(Page<ReservationVO> page,
                                            @Param("userId") Long userId,
                                            @Param("status") Integer status,
                                            @Param("isAdmin") Boolean isAdmin);
}
