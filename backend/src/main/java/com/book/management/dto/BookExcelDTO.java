package com.book.management.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@Data
public class BookExcelDTO {

    @ExcelProperty("ISBN")
    @ColumnWidth(20)
    @NotBlank(message = "ISBN号不能为空")
    @Pattern(regexp = "^(\\d{10}|\\d{13})$", message = "ISBN格式不正确，请输入10位或13位数字")
    private String isbn;

    @ExcelProperty("图书条码")
    @ColumnWidth(20)
    private String barcode;

    @ExcelProperty("书名")
    @ColumnWidth(30)
    @NotBlank(message = "书名不能为空")
    private String title;

    @ExcelProperty("作者")
    @ColumnWidth(20)
    @NotBlank(message = "作者不能为空")
    private String author;

    @ExcelProperty("分类")
    @ColumnWidth(15)
    @NotBlank(message = "分类不能为空")
    private String categoryName;

    @ExcelProperty("出版社")
    @ColumnWidth(20)
    private String publisher;

    @ExcelProperty("出版日期")
    @ColumnWidth(15)
    private String publishDate;

    @ExcelProperty("库存")
    @ColumnWidth(10)
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    private Integer stock;

    @ExcelProperty("简介")
    @ColumnWidth(40)
    private String description;
}
