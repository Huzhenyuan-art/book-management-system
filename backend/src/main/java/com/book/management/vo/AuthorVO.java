package com.book.management.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AuthorVO {
    private Long id;
    private String name;
    private String nationality;
    private String biography;
    private LocalDateTime birthDate;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
