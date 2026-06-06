package com.book.management.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PointsChangeDTO {
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "变动积分不能为空")
    private Integer points;

    @NotBlank(message = "变动类型不能为空")
    private String type;

    private String source;

    private Long relatedId;

    private String operator;
}
