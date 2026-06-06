package com.book.management.enums;

import lombok.Getter;

@Getter
public enum NotificationType {
    ANNOUNCEMENT("ANNOUNCEMENT", "系统公告"),
    BORROW_DUE("BORROW_DUE", "到期提醒"),
    BORROW_SUCCESS("BORROW_SUCCESS", "借阅成功"),
    RETURN_SUCCESS("RETURN_SUCCESS", "归还成功"),
    RESERVATION_SUCCESS("RESERVATION_SUCCESS", "预约成功"),
    RESERVATION_CONFIRMED("RESERVATION_CONFIRMED", "预约确认"),
    OVERDUE("OVERDUE", "逾期提醒"),
    OVERDUE_REMINDER("OVERDUE_REMINDER", "逾期提醒"),
    SYSTEM("SYSTEM", "系统通知");

    private final String code;
    private final String description;

    NotificationType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static NotificationType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (NotificationType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
