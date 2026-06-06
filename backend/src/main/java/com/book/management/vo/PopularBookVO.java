package com.book.management.vo;

import lombok.Data;

@Data
public class PopularBookVO {
    private Long bookId;
    private String title;
    private String author;
    private String categoryName;
    private Integer borrowCount;
}
