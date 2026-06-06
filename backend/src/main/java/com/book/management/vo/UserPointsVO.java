package com.book.management.vo;

import lombok.Data;

@Data
public class UserPointsVO {
    private Long userId;
    private String username;
    private String nickname;
    private Integer currentPoints;
    private Long levelId;
    private String levelName;
    private String levelCode;
    private String levelDescription;
    private Integer nextLevelPoints;
    private Integer pointsToNextLevel;
    private String nextLevelName;
}
