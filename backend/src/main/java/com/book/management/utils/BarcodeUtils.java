package com.book.management.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.entity.Book;
import com.book.management.mapper.BookMapper;

public class BarcodeUtils {

    private BarcodeUtils() {
    }

    public static String generateUniqueBarcode(BookMapper bookMapper) {
        String barcode = IsbnValidator.generateBarcode();
        Long count = bookMapper.selectCount(
                new LambdaQueryWrapper<Book>().eq(Book::getBarcode, barcode));
        while (count > 0) {
            barcode = IsbnValidator.generateBarcode();
            count = bookMapper.selectCount(
                    new LambdaQueryWrapper<Book>().eq(Book::getBarcode, barcode));
        }
        return barcode;
    }

    public static String generateUniqueBarcodeWithCheck(
            BookMapper bookMapper,
            String proposedBarcode) {
        if (!org.springframework.util.StringUtils.hasText(proposedBarcode)) {
            return generateUniqueBarcode(bookMapper);
        }
        Long count = bookMapper.selectCount(
                new LambdaQueryWrapper<Book>().eq(Book::getBarcode, proposedBarcode));
        if (count > 0) {
            return generateUniqueBarcode(bookMapper);
        }
        return proposedBarcode;
    }
}
