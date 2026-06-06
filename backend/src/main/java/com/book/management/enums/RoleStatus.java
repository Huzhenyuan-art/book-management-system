package com.book.management.enums;

import lombok.Getter;

@Getter
public enum RoleStatus {
    DISABLED(0, "禁用"),
    ENABLED(1, "启用");

    private final Integer code;
    private final String description;

    RoleStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static RoleStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RoleStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
