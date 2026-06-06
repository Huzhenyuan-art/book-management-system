package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.common.SecurityUtils;
import com.book.management.entity.Reservation;
import com.book.management.entity.User;
import com.book.management.mapper.UserMapper;
import com.book.management.service.NotificationService;
import com.book.management.service.ReservationService;
import com.book.management.vo.ReservationVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservation")
public class ReservationController {

    private final ReservationService reservationService;
    private final NotificationService notificationService;
    private final UserMapper userMapper;

    public ReservationController(ReservationService reservationService,
                                 NotificationService notificationService,
                                 UserMapper userMapper) {
        this.reservationService = reservationService;
        this.notificationService = notificationService;
        this.userMapper = userMapper;
    }

    @PostMapping("/{bookId}")
    public Result<Reservation> reserve(@PathVariable Long bookId) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        Long userId = user.getId();
        String role = user.getRole();

        try {
            Reservation reservation = reservationService.reserveBook(user.getId(), bookId);
            notificationService.sendReservationSuccess(user.getId(), bookId, reservation.getId());
            return Result.success(reservation);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/page")
    public Result<Page<ReservationVO>> getPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        Long userId = user.getId();
        String role = user.getRole();

        Page<ReservationVO> page = reservationService.getReservationPage(
                user.getId(), current, size, status, user.getRole());
        return Result.success(page);
    }

    @PostMapping("/cancel/{reservationId}")
    public Result<Reservation> cancel(@PathVariable Long reservationId) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        Long userId = user.getId();
        String role = user.getRole();

        try {
            Reservation reservation = reservationService.cancelReservation(
                    user.getId(), reservationId, user.getRole());
            return Result.success(reservation);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/borrow/{reservationId}")
    public Result<Reservation> convertToBorrow(@PathVariable Long reservationId) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        Long userId = user.getId();
        String role = user.getRole();

        try {
            Reservation reservation = reservationService.convertToBorrow(
                    user.getId(), reservationId, user.getRole());
            return Result.success(reservation);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{reservationId}")
    public Result<ReservationVO> getDetail(@PathVariable Long reservationId) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        Long userId = user.getId();
        String role = user.getRole();

        try {
            ReservationVO vo = reservationService.getReservationDetail(
                    user.getId(), reservationId, user.getRole());
            return Result.success(vo);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
