package com.book.management.converter;

import com.book.management.entity.Book;
import com.book.management.entity.BorrowRecord;
import com.book.management.entity.Category;
import com.book.management.entity.Reservation;
import com.book.management.entity.User;
import com.book.management.enums.ReservationStatus;
import com.book.management.dto.BookExcelDTO;
import com.book.management.vo.BookRecommendVO;
import com.book.management.vo.OverdueRecordVO;
import com.book.management.vo.ReservationVO;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EntityConverter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private EntityConverter() {
    }

    public static BookRecommendVO toBookRecommendVO(Book book, String categoryName, String recommendReason) {
        BookRecommendVO vo = new BookRecommendVO();
        vo.setId(book.getId());
        vo.setIsbn(book.getIsbn());
        vo.setTitle(book.getTitle());
        vo.setAuthor(book.getAuthor());
        vo.setPublisher(book.getPublisher());
        vo.setCategoryName(categoryName);
        vo.setStock(book.getStock());
        vo.setCoverUrl(book.getCoverUrl());
        vo.setDescription(book.getDescription());
        vo.setRecommendReason(recommendReason);
        return vo;
    }

    public static OverdueRecordVO toOverdueRecordVO(BorrowRecord record, User user, Book book) {
        OverdueRecordVO vo = new OverdueRecordVO();
        vo.setId(record.getId());
        vo.setUserId(record.getUserId());
        vo.setBookId(record.getBookId());
        vo.setBorrowTime(record.getBorrowTime());
        vo.setDueTime(record.getDueTime());
        vo.setLastRenewTime(record.getLastRenewTime());
        vo.setRenewCount(record.getRenewCount());
        vo.setStatus(record.getStatus());

        if (record.getDueTime() != null) {
            int overdueDays = (int) ChronoUnit.DAYS.between(
                    record.getDueTime().toLocalDate(),
                    LocalDate.now());
            vo.setOverdueDays(overdueDays);
        }

        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
        }

        if (book != null) {
            vo.setBookTitle(book.getTitle());
            vo.setBookAuthor(book.getAuthor());
        }

        return vo;
    }

    public static List<OverdueRecordVO> toOverdueRecordVOList(
            List<BorrowRecord> records,
            Map<Long, User> userMap,
            Map<Long, Book> bookMap) {
        return records.stream()
                .map(record -> toOverdueRecordVO(
                        record,
                        userMap.get(record.getUserId()),
                        bookMap.get(record.getBookId())))
                .collect(Collectors.toList());
    }

    public static ReservationVO toReservationVO(
            Reservation reservation,
            User user,
            Book book) {
        ReservationVO vo = new ReservationVO();
        vo.setId(reservation.getId());
        vo.setUserId(reservation.getUserId());
        vo.setBookId(reservation.getBookId());
        vo.setReserveTime(reservation.getReserveTime());
        vo.setExpireTime(reservation.getExpireTime());
        vo.setBorrowTime(reservation.getBorrowTime());
        vo.setCancelTime(reservation.getCancelTime());
        vo.setStatus(reservation.getStatus());
        vo.setRemark(reservation.getRemark());
        vo.setCreateTime(reservation.getCreateTime());
        vo.setUpdateTime(reservation.getUpdateTime());

        ReservationStatus status = ReservationStatus.fromCode(reservation.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDescription());
        }

        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
        }

        if (book != null) {
            vo.setBookTitle(book.getTitle());
            vo.setBookIsbn(book.getIsbn());
            vo.setBookAuthor(book.getAuthor());
            vo.setBookCoverUrl(book.getCoverUrl());
        }

        return vo;
    }

    public static List<ReservationVO> toReservationVOList(
            List<Reservation> reservations,
            Map<Long, User> userMap,
            Map<Long, Book> bookMap) {
        return reservations.stream()
                .map(reservation -> toReservationVO(
                        reservation,
                        userMap.get(reservation.getUserId()),
                        bookMap.get(reservation.getBookId())))
                .collect(Collectors.toList());
    }

    public static BookExcelDTO toBookExcelDTO(Book book, Map<Long, String> categoryMap) {
        BookExcelDTO dto = new BookExcelDTO();
        dto.setIsbn(book.getIsbn());
        dto.setBarcode(book.getBarcode());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setCategoryName(categoryMap.getOrDefault(book.getCategoryId(), "未知"));
        dto.setPublisher(book.getPublisher());
        dto.setPublishDate(book.getPublishDate() != null ?
                book.getPublishDate().format(DATE_FORMATTER) : "");
        dto.setStock(book.getStock());
        dto.setDescription(book.getDescription());
        return dto;
    }

    public static List<BookExcelDTO> toBookExcelDTOList(List<Book> books, List<Category> categories) {
        Map<Long, String> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        return books.stream()
                .map(book -> toBookExcelDTO(book, categoryMap))
                .collect(Collectors.toList());
    }
}
