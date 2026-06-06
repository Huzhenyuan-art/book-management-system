package com.book.management.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.converter.EntityConverter;
import com.book.management.dto.BookExcelDTO;
import com.book.management.entity.Book;
import com.book.management.entity.BorrowRecord;
import com.book.management.entity.Category;
import com.book.management.enums.BorrowStatus;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.BorrowRecordMapper;
import com.book.management.mapper.CategoryMapper;
import com.book.management.service.BookService;
import com.book.management.utils.BarcodeUtils;
import com.book.management.utils.IsbnValidator;
import com.book.management.vo.BookRecommendVO;
import com.book.management.wrapper.BookQueryWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookServiceImpl implements BookService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final BookMapper bookMapper;
    private final BorrowRecordMapper borrowRecordMapper;
    private final CategoryMapper categoryMapper;

    public BookServiceImpl(BookMapper bookMapper,
                           BorrowRecordMapper borrowRecordMapper,
                           CategoryMapper categoryMapper) {
        this.bookMapper = bookMapper;
        this.borrowRecordMapper = borrowRecordMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public Page<Book> getPage(Integer current, Integer size, String keyword, String title,
                              String author, String publisher, String isbn, Long categoryId,
                              Integer stockMin, Integer stockMax, LocalDate publishDateStart,
                              LocalDate publishDateEnd, String sortField, String sortOrder) {
        Page<Book> page = new Page<>(current, size);
        LambdaQueryWrapper<Book> queryWrapper = BookQueryWrapper.buildQueryWrapper(
                keyword, title, author, publisher, isbn, categoryId,
                stockMin, stockMax, publishDateStart, publishDateEnd);
        BookQueryWrapper.applySort(queryWrapper, sortField, sortOrder);
        return bookMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Map<String, Object> validateIsbn(String isbn) {
        boolean valid = IsbnValidator.isValidIsbn(isbn);
        Map<String, Object> result = new HashMap<>();
        result.put("valid", valid);
        result.put("isbn", isbn);
        if (!valid) {
            result.put("message", "ISBN格式不正确，请输入有效的10位或13位ISBN号");
        }
        return result;
    }

    @Override
    public Map<String, String> generateBarcode() {
        String barcode = BarcodeUtils.generateUniqueBarcode(bookMapper);
        Map<String, String> result = new HashMap<>();
        result.put("barcode", barcode);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Book book) {
        if (!IsbnValidator.isValidIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("ISBN格式不正确，请输入有效的10位或13位ISBN号");
        }
        if (!StringUtils.hasText(book.getBarcode())) {
            book.setBarcode(BarcodeUtils.generateUniqueBarcode(bookMapper));
        }
        bookMapper.insert(book);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Book book) {
        if (!IsbnValidator.isValidIsbn(book.getIsbn())) {
            throw new IllegalArgumentException("ISBN格式不正确，请输入有效的10位或13位ISBN号");
        }
        bookMapper.updateById(book);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Long count = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>().eq(BorrowRecord::getBookId, id));
        if (count > 0) {
            throw new IllegalArgumentException("该图书已有借阅记录，无法删除");
        }
        bookMapper.deleteById(id);
    }

    @Override
    public Book getById(Long id) {
        return bookMapper.selectById(id);
    }

    @Override
    public void exportBooks(HttpServletResponse response, String keyword, String title,
                            String author, String publisher, String isbn, Long categoryId,
                            Integer stockMin, Integer stockMax, LocalDate publishDateStart,
                            LocalDate publishDateEnd) throws IOException {
        LambdaQueryWrapper<Book> queryWrapper = BookQueryWrapper.buildQueryWrapper(
                keyword, title, author, publisher, isbn, categoryId,
                stockMin, stockMax, publishDateStart, publishDateEnd);
        queryWrapper.orderByDesc(Book::getCreateTime);

        List<Book> books = bookMapper.selectList(queryWrapper);
        List<Category> categories = categoryMapper.selectList(null);
        List<BookExcelDTO> excelList = EntityConverter.toBookExcelDTOList(books, categories);

        setExportResponseHeader(response);
        EasyExcel.write(response.getOutputStream(), BookExcelDTO.class)
                .sheet("图书列表")
                .doWrite(excelList);
    }

    private void setExportResponseHeader(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("图书数据_" + LocalDate.now(), StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
    }

    @Override
    public List<BookRecommendVO> getRecommendations(Long id, Integer limit, String historyIds) {
        Book currentBook = bookMapper.selectById(id);
        if (currentBook == null) {
            throw new IllegalArgumentException("图书不存在");
        }

        List<BookRecommendVO> recommendations = new ArrayList<>();
        Map<Long, String> categoryMap = getCategoryMap();
        List<Long> excludeIds = buildExcludeIds(id, historyIds);

        addCategoryRecommendations(recommendations, currentBook, excludeIds, categoryMap, limit);
        int remaining = limit - recommendations.size();

        if (remaining > 0 && StringUtils.hasText(historyIds)) {
            addHistoryRecommendations(recommendations, historyIds, excludeIds, categoryMap, remaining);
            remaining = limit - recommendations.size();
        }

        if (remaining > 0) {
            addPopularRecommendations(recommendations, excludeIds, categoryMap, remaining);
        }

        return recommendations;
    }

    private Map<Long, String> getCategoryMap() {
        return categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
    }

    private List<Long> buildExcludeIds(Long id, String historyIds) {
        List<Long> excludeIds = new ArrayList<>();
        excludeIds.add(id);
        if (StringUtils.hasText(historyIds)) {
            for (String hid : historyIds.split(",")) {
                try {
                    Long historyId = Long.parseLong(hid.trim());
                    if (!excludeIds.contains(historyId)) {
                        excludeIds.add(historyId);
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return excludeIds;
    }

    private void addCategoryRecommendations(List<BookRecommendVO> recommendations,
                                            Book currentBook,
                                            List<Long> excludeIds,
                                            Map<Long, String> categoryMap,
                                            Integer limit) {
        Page<Book> page = BookQueryWrapper.buildLimitedPage(limit);
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<Book>()
                .eq(Book::getCategoryId, currentBook.getCategoryId())
                .notIn(Book::getId, excludeIds)
                .orderByDesc(Book::getCreateTime);
        List<Book> categoryBooks = bookMapper.selectPage(page, queryWrapper).getRecords();

        for (Book book : categoryBooks) {
            recommendations.add(EntityConverter.toBookRecommendVO(
                    book, categoryMap.getOrDefault(book.getCategoryId(), "未知"), "同类推荐"));
            excludeIds.add(book.getId());
        }
    }

    private void addHistoryRecommendations(List<BookRecommendVO> recommendations,
                                           String historyIds,
                                           List<Long> excludeIds,
                                           Map<Long, String> categoryMap,
                                           int remaining) {
        List<Long> historyCategoryIds = getHistoryCategoryIds(historyIds, excludeIds.get(0));
        if (historyCategoryIds.isEmpty()) {
            return;
        }

        Page<Book> page = BookQueryWrapper.buildLimitedPage(remaining);
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<Book>()
                .in(Book::getCategoryId, historyCategoryIds)
                .notIn(Book::getId, excludeIds)
                .orderByDesc(Book::getCreateTime);
        List<Book> historyBooks = bookMapper.selectPage(page, queryWrapper).getRecords();

        for (Book book : historyBooks) {
            recommendations.add(EntityConverter.toBookRecommendVO(
                    book, categoryMap.getOrDefault(book.getCategoryId(), "未知"), "浏览历史"));
            excludeIds.add(book.getId());
        }
    }

    private List<Long> getHistoryCategoryIds(String historyIds, Long currentBookId) {
        List<Long> historyIdList = parseHistoryIds(historyIds, currentBookId);
        if (historyIdList.isEmpty()) {
            return new ArrayList<>();
        }

        List<Book> historyBooks = bookMapper.selectBatchIds(historyIdList);
        List<Long> historyCategoryIds = new ArrayList<>();
        for (Book historyBook : historyBooks) {
            if (historyBook != null && !historyCategoryIds.contains(historyBook.getCategoryId())) {
                historyCategoryIds.add(historyBook.getCategoryId());
            }
        }
        return historyCategoryIds;
    }

    private List<Long> parseHistoryIds(String historyIds, Long currentBookId) {
        List<Long> historyIdList = new ArrayList<>();
        for (String hid : historyIds.split(",")) {
            try {
                Long historyId = Long.parseLong(hid.trim());
                if (!historyIdList.contains(historyId) && !historyId.equals(currentBookId)) {
                    historyIdList.add(historyId);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return historyIdList;
    }

    private void addPopularRecommendations(List<BookRecommendVO> recommendations,
                                           List<Long> excludeIds,
                                           Map<Long, String> categoryMap,
                                           int remaining) {
        Page<Book> page = BookQueryWrapper.buildLimitedPage(remaining);
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<Book>()
                .notIn(Book::getId, excludeIds)
                .orderByDesc(Book::getCreateTime);
        List<Book> popularBooks = bookMapper.selectPage(page, queryWrapper).getRecords();

        for (Book book : popularBooks) {
            recommendations.add(EntityConverter.toBookRecommendVO(
                    book, categoryMap.getOrDefault(book.getCategoryId(), "未知"), "热门推荐"));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importBooks(MultipartFile file) throws IOException {
        validateImportFile(file);

        Map<String, Long> categoryNameMap = getCategoryNameMap();
        List<BookExcelDTO> validList = new ArrayList<>();
        List<String> errorList = new ArrayList<>();

        parseExcelFile(file, categoryNameMap, validList, errorList);

        if (!errorList.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("errorCount", errorList.size());
            result.put("errors", errorList);
            throw new IllegalArgumentException("数据校验失败，共" + errorList.size() + "条错误");
        }

        return processValidBooks(validList, categoryNameMap);
    }

    private void validateImportFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请选择要上传的文件");
        }
        String fileName = file.getOriginalFilename();
        if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
            throw new IllegalArgumentException("文件格式不正确，请上传Excel文件");
        }
    }

    private Map<String, Long> getCategoryNameMap() {
        List<Category> categories = categoryMapper.selectList(null);
        return categories.stream()
                .collect(Collectors.toMap(Category::getName, Category::getId, (k1, k2) -> k1));
    }

    private void parseExcelFile(MultipartFile file,
                                Map<String, Long> categoryNameMap,
                                List<BookExcelDTO> validList,
                                List<String> errorList) throws IOException {
        EasyExcel.read(file.getInputStream(), BookExcelDTO.class, new AnalysisEventListener<BookExcelDTO>() {
            private int rowNum = 1;

            @Override
            public void invoke(BookExcelDTO dto, AnalysisContext context) {
                rowNum++;
                validateBookRow(dto, rowNum, categoryNameMap, validList, errorList);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        }).sheet().doRead();
    }

    private void validateBookRow(BookExcelDTO dto, int rowNum,
                                 Map<String, Long> categoryNameMap,
                                 List<BookExcelDTO> validList,
                                 List<String> errorList) {
        StringBuilder errors = new StringBuilder();

        validateIsbn(dto.getIsbn(), errors);
        validateRequiredField(dto.getTitle(), "书名", errors);
        validateRequiredField(dto.getAuthor(), "作者", errors);
        validateCategory(dto.getCategoryName(), categoryNameMap, errors);
        validateStock(dto.getStock(), errors);
        validatePublishDate(dto.getPublishDate(), errors);

        if (errors.length() > 0) {
            errorList.add("第" + rowNum + "行: " + errors);
        } else {
            validList.add(dto);
        }
    }

    private void validateIsbn(String isbn, StringBuilder errors) {
        if (!StringUtils.hasText(isbn)) {
            errors.append("ISBN不能为空; ");
        } else if (!isbn.matches("^(\\d{10}|\\d{13})$")) {
            errors.append("ISBN格式不正确; ");
        } else if (!IsbnValidator.isValidIsbn(isbn)) {
            errors.append("ISBN校验位不正确; ");
        }
    }

    private void validateRequiredField(String value, String fieldName, StringBuilder errors) {
        if (!StringUtils.hasText(value)) {
            errors.append(fieldName).append("不能为空; ");
        }
    }

    private void validateCategory(String categoryName, Map<String, Long> categoryNameMap,
                                  StringBuilder errors) {
        if (!StringUtils.hasText(categoryName)) {
            errors.append("分类不能为空; ");
        } else if (!categoryNameMap.containsKey(categoryName)) {
            errors.append("分类[").append(categoryName).append("]不存在; ");
        }
    }

    private void validateStock(Integer stock, StringBuilder errors) {
        if (stock == null) {
            errors.append("库存不能为空; ");
        } else if (stock < 0) {
            errors.append("库存不能为负数; ");
        }
    }

    private void validatePublishDate(String publishDate, StringBuilder errors) {
        if (StringUtils.hasText(publishDate)) {
            try {
                LocalDate.parse(publishDate, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                errors.append("出版日期格式不正确，请使用yyyy-MM-dd格式; ");
            }
        }
    }

    private Map<String, Object> processValidBooks(List<BookExcelDTO> validList,
                                                  Map<String, Long> categoryNameMap) {
        int successCount = 0;
        int skipCount = 0;
        List<String> importErrors = new ArrayList<>();

        List<String> existingIsbns = getExistingIsbns(validList);

        for (int i = 0; i < validList.size(); i++) {
            BookExcelDTO dto = validList.get(i);
            try {
                if (existingIsbns.contains(dto.getIsbn())) {
                    skipCount++;
                    continue;
                }
                Book book = convertToBook(dto, categoryNameMap);
                bookMapper.insert(book);
                successCount++;
            } catch (Exception e) {
                importErrors.add("第" + (i + 2) + "行导入失败: " + e.getMessage());
            }
        }

        return buildImportResult(successCount, skipCount, importErrors);
    }

    private List<String> getExistingIsbns(List<BookExcelDTO> validList) {
        List<String> isbns = validList.stream()
                .map(BookExcelDTO::getIsbn)
                .collect(Collectors.toList());
        List<Book> existingBooks = bookMapper.selectList(
                new LambdaQueryWrapper<Book>().in(Book::getIsbn, isbns));
        return existingBooks.stream()
                .map(Book::getIsbn)
                .collect(Collectors.toList());
    }

    private Book convertToBook(BookExcelDTO dto, Map<String, Long> categoryNameMap) {
        Book book = new Book();
        book.setIsbn(dto.getIsbn());
        book.setBarcode(BarcodeUtils.generateUniqueBarcodeWithCheck(bookMapper, dto.getBarcode()));
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setCategoryId(categoryNameMap.get(dto.getCategoryName()));
        book.setPublisher(dto.getPublisher());
        if (StringUtils.hasText(dto.getPublishDate())) {
            book.setPublishDate(LocalDate.parse(dto.getPublishDate(), DATE_FORMATTER));
        }
        book.setStock(dto.getStock());
        book.setDescription(dto.getDescription());
        return book;
    }

    private Map<String, Object> buildImportResult(int successCount, int skipCount,
                                                  List<String> importErrors) {
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("skipCount", skipCount);
        result.put("errorCount", importErrors.size());
        if (!importErrors.isEmpty()) {
            result.put("errors", importErrors);
        }

        if (successCount > 0) {
            return result;
        } else if (!importErrors.isEmpty()) {
            throw new RuntimeException("导入失败");
        } else {
            throw new IllegalArgumentException("所有数据已存在，未导入任何数据");
        }
    }
}
