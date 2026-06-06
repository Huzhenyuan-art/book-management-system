package com.book.management.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginVO {
    private String token;
    private String username;
    private String nickname;
    private String role;
    private Long userId;
    private Integer points;
    private Long levelId;
    private String levelName;
    private String levelCode;
}
