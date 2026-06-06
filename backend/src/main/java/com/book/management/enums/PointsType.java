package com.book.management.enums;

import lombok.Getter;

@Getter
public enum PointsType {
    BORROW("BORROW", "借阅图书"),
    RETURN("RETURN", "归还图书"),
    REVIEW("REVIEW", "评价图书"),
    ADMIN_ADD("ADMIN_ADD", "管理员增加"),
    ADMIN_SUBTRACT("ADMIN_SUBTRACT", "管理员扣减");

    private final String code;
    private final String description;

    PointsType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static PointsType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PointsType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
