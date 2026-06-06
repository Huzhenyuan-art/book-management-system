package com.book.management.enums;

import lombok.Getter;

@Getter
public enum AnnouncementStatus {
    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    WITHDRAWN(2, "已下架");

    private final Integer code;
    private final String description;

    AnnouncementStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static AnnouncementStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (AnnouncementStatus status : values()) {
            if (status.getCode().equals(code)) {
                return status;
            }
        }
        return null;
    }
}
