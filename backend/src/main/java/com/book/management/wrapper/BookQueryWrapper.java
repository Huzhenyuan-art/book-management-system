package com.book.management.wrapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.Book;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BookQueryWrapper {

    private BookQueryWrapper() {
    }

    public static LambdaQueryWrapper<Book> buildQueryWrapper(
            String keyword,
            String title,
            String author,
            String publisher,
            String isbn,
            Long categoryId,
            Integer stockMin,
            Integer stockMax,
            LocalDate publishDateStart,
            LocalDate publishDateEnd) {

        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            queryWrapper.and(w -> w
                    .like(Book::getTitle, keyword)
                    .or().like(Book::getAuthor, keyword)
                    .or().like(Book::getPublisher, keyword)
                    .or().like(Book::getIsbn, keyword)
                    .or().like(Book::getBarcode, keyword)
            );
        }

        queryWrapper.like(StringUtils.hasText(title), Book::getTitle, title);
        queryWrapper.like(StringUtils.hasText(author), Book::getAuthor, author);
        queryWrapper.like(StringUtils.hasText(publisher), Book::getPublisher, publisher);
        queryWrapper.like(StringUtils.hasText(isbn), Book::getIsbn, isbn);
        queryWrapper.eq(categoryId != null, Book::getCategoryId, categoryId);
        queryWrapper.ge(stockMin != null, Book::getStock, stockMin);
        queryWrapper.le(stockMax != null, Book::getStock, stockMax);
        queryWrapper.ge(publishDateStart != null, Book::getPublishDate, publishDateStart);
        queryWrapper.le(publishDateEnd != null, Book::getPublishDate, publishDateEnd);

        return queryWrapper;
    }

    public static void applySort(
            LambdaQueryWrapper<Book> queryWrapper,
            String sortField,
            String sortOrder) {

        if (StringUtils.hasText(sortField)) {
            String[] fields = sortField.split(",");
            String[] orders = sortOrder != null ? sortOrder.split(",") : new String[]{"desc"};
            for (int i = 0; i < fields.length; i++) {
                String field = fields[i].trim();
                boolean isAsc = i < orders.length && "asc".equalsIgnoreCase(orders[i].trim());
                applySingleSort(queryWrapper, field, isAsc);
            }
        } else {
            queryWrapper.orderByDesc(Book::getCreateTime);
        }
    }

    private static void applySingleSort(
            LambdaQueryWrapper<Book> queryWrapper,
            String field,
            boolean isAsc) {
        switch (field) {
            case "isbn":
                queryWrapper.orderBy(true, isAsc, Book::getIsbn);
                break;
            case "title":
                queryWrapper.orderBy(true, isAsc, Book::getTitle);
                break;
            case "author":
                queryWrapper.orderBy(true, isAsc, Book::getAuthor);
                break;
            case "publisher":
                queryWrapper.orderBy(true, isAsc, Book::getPublisher);
                break;
            case "stock":
                queryWrapper.orderBy(true, isAsc, Book::getStock);
                break;
            case "publishDate":
                queryWrapper.orderBy(true, isAsc, Book::getPublishDate);
                break;
            case "createTime":
                queryWrapper.orderBy(true, isAsc, Book::getCreateTime);
                break;
            default:
                break;
        }
    }

    public static <T> Page<T> buildPageWithLimit(int current, int size, int limit) {
        Page<T> page = new Page<>(current, Math.min(size, limit));
        return page;
    }

    public static <T> Page<T> buildLimitedPage(int limit) {
        Page<T> page = new Page<>(1, limit);
        page.setSearchCount(false);
        return page;
    }
}
