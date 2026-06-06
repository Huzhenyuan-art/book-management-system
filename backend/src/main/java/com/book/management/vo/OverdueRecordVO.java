package com.book.management.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OverdueRecordVO {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private Long bookId;
    private String bookTitle;
    private String bookAuthor;
    private LocalDateTime borrowTime;
    private LocalDateTime dueTime;
    private LocalDateTime lastRenewTime;
    private Integer renewCount;
    private Integer overdueDays;
    private Integer status;
}
