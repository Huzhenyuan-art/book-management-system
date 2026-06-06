package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.PointsChangeDTO;
import com.book.management.entity.Book;
import com.book.management.entity.BorrowRecord;
import com.book.management.entity.Reservation;
import com.book.management.entity.User;
import com.book.management.enums.BorrowStatus;
import com.book.management.enums.PointsType;
import com.book.management.enums.ReservationStatus;
import com.book.management.enums.UserRole;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.BorrowRecordMapper;
import com.book.management.mapper.ReservationMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.NotificationService;
import com.book.management.service.ReservationService;
import com.book.management.service.UserPointsService;
import com.book.management.vo.ReservationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final ReservationMapper reservationMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final UserPointsService userPointsService;
    private final NotificationService notificationService;

    public ReservationServiceImpl(ReservationMapper reservationMapper,
                                  BookMapper bookMapper,
                                  UserMapper userMapper,
                                  BorrowRecordMapper borrowRecordMapper,
                                  UserPointsService userPointsService,
                                  NotificationService notificationService) {
        this.reservationMapper = reservationMapper;
        this.bookMapper = bookMapper;
        this.userMapper = userMapper;
        this.borrowRecordMapper = borrowRecordMapper;
        this.userPointsService = userPointsService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Reservation reserveBook(Long userId, Long bookId) {
        Book book = validateBookExists(bookId);
        validateBookStock(book);
        validateActiveReservation(userId, bookId);
        validateActiveBorrow(userId, bookId);
        return createReservation(userId, bookId);
    }

    private Book validateBookExists(Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new RuntimeException("图书不存在");
        }
        return book;
    }

    private void validateBookStock(Book book) {
        if (book.getStock() <= 0) {
            throw new RuntimeException("图书库存不足，无法预约");
        }
    }

    private void validateActiveReservation(Long userId, Long bookId) {
        Long activeCount = reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .eq(Reservation::getBookId, bookId)
                .eq(Reservation::getStatus, ReservationStatus.PENDING.getCode()));
        if (activeCount > 0) {
            throw new RuntimeException("您已预约该图书且尚未处理");
        }
    }

    private void validateActiveBorrow(Long userId, Long bookId) {
        Long borrowCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getBookId, bookId)
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode()));
        if (borrowCount > 0) {
            throw new RuntimeException("您已借阅该图书且尚未归还");
        }
    }

    private Reservation createReservation(Long userId, Long bookId) {
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setBookId(bookId);
        reservation.setReserveTime(LocalDateTime.now());
        reservation.setExpireTime(LocalDateTime.now().plusDays(7));
        reservation.setStatus(ReservationStatus.PENDING.getCode());
        reservationMapper.insert(reservation);
        return reservation;
    }

    @Override
    public Page<ReservationVO> getReservationPage(Long userId, Integer current, Integer size, Integer status, String role) {
        Page<ReservationVO> page = new Page<>(current, size);
        boolean isAdmin = UserRole.ADMIN.getCode().equals(role);
        Page<ReservationVO> resultPage = reservationMapper.getReservationPage(page, userId, status, isAdmin);
        for (ReservationVO vo : resultPage.getRecords()) {
            vo.setStatusName(getStatusName(vo.getStatus()));
        }
        return resultPage;
    }

    @Override
    public ReservationVO getReservationDetail(Long userId, Long reservationId, String role) {
        ReservationVO vo = reservationMapper.getReservationDetail(reservationId);
        if (vo == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!UserRole.ADMIN.getCode().equals(role) && !vo.getUserId().equals(userId)) {
            throw new RuntimeException("无权查看他人的预约记录");
        }
        vo.setStatusName(getStatusName(vo.getStatus()));
        return vo;
    }

    private String getStatusName(Integer status) {
        ReservationStatus reservationStatus = ReservationStatus.fromCode(status);
        if (reservationStatus == null) {
            return "未知";
        }
        return reservationStatus.getDescription();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Reservation cancelReservation(Long userId, Long reservationId, String role) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!UserRole.ADMIN.getCode().equals(role) && !reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权取消他人的预约");
        }
        if (!ReservationStatus.PENDING.getCode().equals(reservation.getStatus())) {
            throw new RuntimeException("只有待借阅状态的预约才能取消");
        }
        reservation.setStatus(ReservationStatus.CANCELLED.getCode());
        reservation.setCancelTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);
        return reservation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Reservation convertToBorrow(Long userId, Long reservationId, String role) {
        Reservation reservation = validateReservationForBorrow(userId, reservationId, role);
        Book book = validateBookAndStock(reservation.getBookId());
        validateNoActiveBorrow(reservation.getUserId(), reservation.getBookId());
        checkAndHandleExpiredReservation(reservation);

        BorrowRecord record = createBorrowRecord(reservation);
        updateBookStock(book);
        User[] users = getUsersBatch(reservation.getUserId(), userId);
        addBorrowPoints(reservation, book, record, users);
        updateReservationToBorrowed(reservation);
        notificationService.sendBorrowSuccess(reservation.getUserId(), reservation.getBookId(), record.getId());

        return reservation;
    }

    private Reservation validateReservationForBorrow(Long userId, Long reservationId, String role) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约记录不存在");
        }
        if (!UserRole.ADMIN.getCode().equals(role) && !reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作他人的预约");
        }
        if (!ReservationStatus.PENDING.getCode().equals(reservation.getStatus())) {
            throw new RuntimeException("只有待借阅状态的预约才能转借阅");
        }
        return reservation;
    }

    private Book validateBookAndStock(Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null || book.getStock() <= 0) {
            throw new RuntimeException("图书库存不足，无法借阅");
        }
        return book;
    }

    private void validateNoActiveBorrow(Long userId, Long bookId) {
        Long borrowCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getBookId, bookId)
                .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode()));
        if (borrowCount > 0) {
            throw new RuntimeException("您已借阅该图书且尚未归还");
        }
    }

    private void checkAndHandleExpiredReservation(Reservation reservation) {
        if (LocalDateTime.now().isAfter(reservation.getExpireTime())) {
            reservation.setStatus(ReservationStatus.EXPIRED.getCode());
            reservationMapper.updateById(reservation);
            throw new RuntimeException("预约已过期，请重新预约");
        }
    }

    private BorrowRecord createBorrowRecord(Reservation reservation) {
        BorrowRecord record = new BorrowRecord();
        record.setUserId(reservation.getUserId());
        record.setBookId(reservation.getBookId());
        record.setBorrowTime(LocalDateTime.now());
        record.setStatus(BorrowStatus.BORROWED.getCode());
        borrowRecordMapper.insert(record);
        return record;
    }

    private void updateBookStock(Book book) {
        book.setStock(book.getStock() - 1);
        bookMapper.updateById(book);
    }

    private User[] getUsersBatch(Long reservationUserId, Long operatorId) {
        List<User> users = userMapper.selectBatchIds(Arrays.asList(reservationUserId, operatorId));
        User user = users.stream()
                .filter(u -> u.getId().equals(reservationUserId))
                .findFirst()
                .orElse(null);
        User operator = users.stream()
                .filter(u -> u.getId().equals(operatorId))
                .findFirst()
                .orElse(null);
        return new User[]{user, operator};
    }

    private void addBorrowPoints(Reservation reservation, Book book, BorrowRecord record, User[] users) {
        User operator = users[1];
        String operatorName = operator != null ? operator.getUsername() : "system";

        PointsChangeDTO pointsDTO = new PointsChangeDTO();
        pointsDTO.setUserId(reservation.getUserId());
        pointsDTO.setPoints(10);
        pointsDTO.setType(PointsType.BORROW.getCode());
        pointsDTO.setSource("借阅图书：" + book.getTitle());
        pointsDTO.setRelatedId(record.getId());
        pointsDTO.setOperator(operatorName);
        userPointsService.addPoints(pointsDTO);
    }

    private void updateReservationToBorrowed(Reservation reservation) {
        reservation.setStatus(ReservationStatus.BORROWED.getCode());
        reservation.setBorrowTime(LocalDateTime.now());
        reservationMapper.updateById(reservation);
    }
}
