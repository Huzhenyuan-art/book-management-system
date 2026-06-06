package com.book.management.vo;

import lombok.Data;

@Data
public class CategoryStatsVO {
    private Long categoryId;
    private String categoryName;
    private Integer bookCount;
    private Integer borrowCount;
    private Integer totalStock;
    private Integer availableStock;
    private Integer outOfStockCount;
    private Integer activeBorrowCount;
}
