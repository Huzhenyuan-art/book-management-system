package com.book.management.vo;

import lombok.Data;

@Data
public class BookRecommendVO {
    private Long id;
    private String isbn;
    private String title;
    private String author;
    private String publisher;
    private String categoryName;
    private Integer stock;
    private String coverUrl;
    private String description;
    private String recommendReason;
}
