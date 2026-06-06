package com.book.management.enums;

import lombok.Getter;

@Getter
public enum BorrowStatus {
    BORROWED(0, "借阅中"),
    RETURNED(1, "已归还"),
    OVERDUE(2, "逾期");

    private final Integer code;
    private final String description;

    BorrowStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static BorrowStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (BorrowStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
