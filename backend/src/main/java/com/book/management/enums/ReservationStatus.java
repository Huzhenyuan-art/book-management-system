package com.book.management.enums;

import lombok.Getter;

@Getter
public enum ReservationStatus {
    PENDING(0, "待处理"),
    CONFIRMED(1, "已确认"),
    CANCELLED(2, "已取消"),
    BORROWED(3, "已借阅"),
    EXPIRED(4, "已过期");

    private final Integer code;
    private final String description;

    ReservationStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static ReservationStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (ReservationStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
