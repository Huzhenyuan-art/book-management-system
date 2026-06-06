package com.book.management.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.BookExcelDTO;
import com.book.management.entity.Book;
import com.book.management.vo.BookRecommendVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface BookService {
    Page<Book> getPage(Integer current, Integer size, String keyword, String title,
                       String author, String publisher, String isbn, Long categoryId,
                       Integer stockMin, Integer stockMax, LocalDate publishDateStart,
                       LocalDate publishDateEnd, String sortField, String sortOrder);

    Map<String, Object> validateIsbn(String isbn);

    Map<String, String> generateBarcode();

    void save(Book book);

    void update(Book book);

    void delete(Long id);

    Book getById(Long id);

    void exportBooks(HttpServletResponse response, String keyword, String title,
                     String author, String publisher, String isbn, Long categoryId,
                     Integer stockMin, Integer stockMax, LocalDate publishDateStart,
                     LocalDate publishDateEnd) throws IOException;

    List<BookRecommendVO> getRecommendations(Long id, Integer limit, String historyIds);

    Map<String, Object> importBooks(MultipartFile file) throws IOException;
}
