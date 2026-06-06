package com.book.management.vo;

import lombok.Data;

@Data
public class OverdueStatsVO {
    private Long totalOverdue;
    private Long currentOverdue;
    private Long returnedOverdue;
    private Double overdueRate;
}
