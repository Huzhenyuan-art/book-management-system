package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.Reservation;
import com.book.management.vo.ReservationVO;

public interface ReservationService {
    Reservation reserveBook(Long userId, Long bookId);

    Page<ReservationVO> getReservationPage(Long userId, Integer current, Integer size, Integer status, String role);

    Reservation cancelReservation(Long userId, Long reservationId, String role);

    Reservation convertToBorrow(Long userId, Long reservationId, String role);

    ReservationVO getReservationDetail(Long userId, Long reservationId, String role);
}
