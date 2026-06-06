package com.book.management.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Data
public class AuthorDTO {
    private Long id;
    @NotBlank(message = "作者姓名不能为空")
    private String name;
    private String nationality;
    private String biography;
    private LocalDateTime birthDate;
}
