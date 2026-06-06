package com.book.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("user_level")
public class UserLevel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String levelName;
    private String levelCode;
    private Integer minPoints;
    private Integer maxPoints;
    private String iconUrl;
    private String description;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
