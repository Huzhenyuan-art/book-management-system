package com.book.management.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
public class AnnouncementDTO {
    private Long id;
    @NotBlank(message = "公告标题不能为空")
    private String title;
    @NotBlank(message = "公告内容不能为空")
    private String content;
    private String type;
    private Integer priority;
    private Integer status;
    private LocalDateTime expireTime;
}
