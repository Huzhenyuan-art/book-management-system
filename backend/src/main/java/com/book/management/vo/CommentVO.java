package com.book.management.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentVO {
    private Long id;
    private Long bookId;
    private Long userId;
    private String username;
    private String nickname;
    private String content;
    private Integer rating;
    private Integer likeCount;
    private Boolean liked;
    private LocalDateTime createTime;
    private String bookTitle;
}
