package com.book.management.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;

@Data
@TableName("book")
public class Book {
    @TableId(type = IdType.AUTO)
    private Long id;
    @NotBlank(message = "ISBN号不能为空")
    @Pattern(regexp = "^(\\d{10}|\\d{13})$", message = "ISBN格式不正确，请输入10位或13位数字")
    private String isbn;
    private String barcode;
    @NotBlank(message = "书名不能为空")
    private String title;
    @NotBlank(message = "作者不能为空")
    private String author;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    private String publisher;
    private LocalDate publishDate;
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    private Integer stock;
    private String description;
    private String coverUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
