package com.book.management.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReservationVO {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private String bookAuthor;
    private String bookCoverUrl;
    private LocalDateTime reserveTime;
    private LocalDateTime expireTime;
    private LocalDateTime borrowTime;
    private LocalDateTime cancelTime;
    private Integer status;
    private String statusName;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
