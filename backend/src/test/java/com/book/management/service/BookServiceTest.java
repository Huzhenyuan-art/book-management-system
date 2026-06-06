package com.book.management.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.Book;
import com.book.management.entity.BorrowRecord;
import com.book.management.entity.Category;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.BorrowRecordMapper;
import com.book.management.mapper.CategoryMapper;
import com.book.management.service.impl.BookServiceImpl;
import com.book.management.utils.BarcodeUtils;
import com.book.management.utils.IsbnValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("图书服务单元测试")
@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BorrowRecordMapper borrowRecordMapper;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book testBook;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("计算机科学");

        testBook = new Book();
        testBook.setId(1L);
        testBook.setIsbn("9787111213826");
        testBook.setBarcode("BC000001");
        testBook.setTitle("Java编程思想");
        testBook.setAuthor("Bruce Eckel");
        testBook.setCategoryId(1L);
        testBook.setPublisher("机械工业出版社");
        testBook.setPublishDate(LocalDate.of(2007, 6, 1));
        testBook.setStock(10);
        testBook.setDescription("经典的Java学习书籍");
        testBook.setCreateTime(LocalDateTime.now());
        testBook.setUpdateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("分页查询图书 - 成功场景")
    void testGetPage() {
        Page<Book> expectedPage = new Page<>(1, 10);
        expectedPage.setRecords(Arrays.asList(testBook));
        expectedPage.setTotal(1L);

        when(bookMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(expectedPage);

        Page<Book> result = bookService.getPage(1, 10, "Java", null, null, null,
                null, null, null, null, null, null, null, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("Java编程思想", result.getRecords().get(0).getTitle());
        verify(bookMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("分页查询图书带所有参数 - 边界场景")
    void testGetPageWithAllParams() {
        Page<Book> expectedPage = new Page<>(1, 10);
        expectedPage.setRecords(Arrays.asList(testBook));

        when(bookMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(expectedPage);

        Page<Book> result = bookService.getPage(1, 10, "Java", "编程", "Bruce",
                "机械工业", "9787111213826", 1L, 0, 100,
                LocalDate.of(2000, 1, 1), LocalDate.of(2023, 12, 31),
                "title", "asc");

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        verify(bookMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("校验有效ISBN - 成功场景")
    void testValidateIsbnValid() {
        try (MockedStatic<IsbnValidator> mockedIsbn = mockStatic(IsbnValidator.class)) {
            mockedIsbn.when(() -> IsbnValidator.isValidIsbn("9787111213826")).thenReturn(true);

            Map<String, Object> result = bookService.validateIsbn("9787111213826");

            assertNotNull(result);
            assertTrue((Boolean) result.get("valid"));
            assertEquals("9787111213826", result.get("isbn"));
            assertNull(result.get("message"));
        }
    }

    @Test
    @DisplayName("校验无效ISBN - 异常场景")
    void testValidateIsbnInvalid() {
        try (MockedStatic<IsbnValidator> mockedIsbn = mockStatic(IsbnValidator.class)) {
            mockedIsbn.when(() -> IsbnValidator.isValidIsbn("invalid")).thenReturn(false);

            Map<String, Object> result = bookService.validateIsbn("invalid");

            assertNotNull(result);
            assertFalse((Boolean) result.get("valid"));
            assertNotNull(result.get("message"));
        }
    }

    @Test
    @DisplayName("生成条码 - 成功场景")
    void testGenerateBarcode() {
        try (MockedStatic<BarcodeUtils> mockedBarcode = mockStatic(BarcodeUtils.class)) {
            mockedBarcode.when(() -> BarcodeUtils.generateUniqueBarcode(bookMapper)).thenReturn("BC123456");

            Map<String, String> result = bookService.generateBarcode();

            assertNotNull(result);
            assertEquals("BC123456", result.get("barcode"));
        }
    }

    @Test
    @DisplayName("保存图书 - 成功场景")
    void testSave() {
        try (MockedStatic<IsbnValidator> mockedIsbn = mockStatic(IsbnValidator.class);
             MockedStatic<BarcodeUtils> mockedBarcode = mockStatic(BarcodeUtils.class)) {

            mockedIsbn.when(() -> IsbnValidator.isValidIsbn("9787111213826")).thenReturn(true);
            mockedBarcode.when(() -> BarcodeUtils.generateUniqueBarcode(bookMapper)).thenReturn("BC000001");
            when(bookMapper.insert(any(Book.class))).thenReturn(1);

            testBook.setBarcode("");
            assertDoesNotThrow(() -> bookService.save(testBook));

            ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
            verify(bookMapper, times(1)).insert(bookCaptor.capture());
            assertEquals("Java编程思想", bookCaptor.getValue().getTitle());
        }
    }

    @Test
    @DisplayName("保存图书带已有条码 - 边界场景")
    void testSaveWithExistingBarcode() {
        try (MockedStatic<IsbnValidator> mockedIsbn = mockStatic(IsbnValidator.class)) {

            mockedIsbn.when(() -> IsbnValidator.isValidIsbn("9787111213826")).thenReturn(true);
            when(bookMapper.insert(any(Book.class))).thenReturn(1);

            assertDoesNotThrow(() -> bookService.save(testBook));

            ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
            verify(bookMapper, times(1)).insert(bookCaptor.capture());
            assertEquals("BC000001", bookCaptor.getValue().getBarcode());
        }
    }

    @Test
    @DisplayName("保存图书无效ISBN - 异常场景")
    void testSaveInvalidIsbn() {
        try (MockedStatic<IsbnValidator> mockedIsbn = mockStatic(IsbnValidator.class)) {

            mockedIsbn.when(() -> IsbnValidator.isValidIsbn("invalid")).thenReturn(false);
            testBook.setIsbn("invalid");

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> bookService.save(testBook));
            assertEquals("ISBN格式不正确，请输入有效的10位或13位ISBN号", exception.getMessage());
            verify(bookMapper, never()).insert(any(Book.class));
        }
    }

    @Test
    @DisplayName("更新图书 - 成功场景")
    void testUpdate() {
        try (MockedStatic<IsbnValidator> mockedIsbn = mockStatic(IsbnValidator.class)) {

            mockedIsbn.when(() -> IsbnValidator.isValidIsbn("9787111213826")).thenReturn(true);
            when(bookMapper.updateById(any(Book.class))).thenReturn(1);

            assertDoesNotThrow(() -> bookService.update(testBook));

            ArgumentCaptor<Book> bookCaptor = ArgumentCaptor.forClass(Book.class);
            verify(bookMapper, times(1)).updateById(bookCaptor.capture());
            assertEquals("Java编程思想", bookCaptor.getValue().getTitle());
        }
    }

    @Test
    @DisplayName("更新图书无效ISBN - 异常场景")
    void testUpdateInvalidIsbn() {
        try (MockedStatic<IsbnValidator> mockedIsbn = mockStatic(IsbnValidator.class)) {

            mockedIsbn.when(() -> IsbnValidator.isValidIsbn("invalid")).thenReturn(false);
            testBook.setIsbn("invalid");

            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> bookService.update(testBook));
            assertEquals("ISBN格式不正确，请输入有效的10位或13位ISBN号", exception.getMessage());
            verify(bookMapper, never()).updateById(any(Book.class));
        }
    }

    @Test
    @DisplayName("删除图书 - 成功场景")
    void testDelete() {
        when(borrowRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);
        when(bookMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> bookService.delete(1L));

        verify(borrowRecordMapper, times(1)).selectCount(any(LambdaQueryWrapper.class));
        verify(bookMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除图书有借阅记录 - 异常场景")
    void testDeleteWithBorrowRecords() {
        when(borrowRecordMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bookService.delete(1L));
        assertEquals("该图书已有借阅记录，无法删除", exception.getMessage());
        verify(bookMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("根据ID查询图书 - 成功场景")
    void testGetById() {
        when(bookMapper.selectById(1L)).thenReturn(testBook);

        Book result = bookService.getById(1L);

        assertNotNull(result);
        assertEquals("Java编程思想", result.getTitle());
        verify(bookMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询不存在的图书 - 边界场景")
    void testGetByIdNotFound() {
        when(bookMapper.selectById(999L)).thenReturn(null);

        Book result = bookService.getById(999L);

        assertNull(result);
        verify(bookMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("获取推荐图书 - 成功场景")
    void testGetRecommendations() {
        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Java核心技术");
        book2.setCategoryId(1L);

        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(categoryMapper.selectList(null)).thenReturn(Arrays.asList(testCategory));
        when(bookMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<Book> page = invocation.getArgument(0);
                    page.setRecords(Arrays.asList(book2));
                    return page;
                });

        List<?> result = bookService.getRecommendations(1L, 6, null);

        assertNotNull(result);
        assertFalse(result.isEmpty());
        verify(bookMapper, atLeastOnce()).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("获取推荐图书不存在 - 异常场景")
    void testGetRecommendationsNotFound() {
        when(bookMapper.selectById(999L)).thenReturn(null);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> bookService.getRecommendations(999L, 6, null));
        assertEquals("图书不存在", exception.getMessage());
    }

    @Test
    @DisplayName("获取推荐图书带历史记录 - 边界场景")
    void testGetRecommendationsWithHistory() {
        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Java核心技术");
        book2.setCategoryId(1L);

        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(categoryMapper.selectList(null)).thenReturn(Arrays.asList(testCategory));
        when(bookMapper.selectBatchIds(anyList())).thenReturn(Arrays.asList(testBook));
        when(bookMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<Book> page = invocation.getArgument(0);
                    page.setRecords(Arrays.asList(book2));
                    return page;
                });

        List<?> result = bookService.getRecommendations(1L, 6, "2,3");

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("获取推荐图书历史记录为空 - 边界场景")
    void testGetRecommendationsWithEmptyHistory() {
        Book book2 = new Book();
        book2.setId(2L);
        book2.setTitle("Java核心技术");
        book2.setCategoryId(1L);

        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(categoryMapper.selectList(null)).thenReturn(Arrays.asList(testCategory));
        when(bookMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<Book> page = invocation.getArgument(0);
                    page.setRecords(Arrays.asList(book2));
                    return page;
                });

        List<?> result = bookService.getRecommendations(1L, 6, "");

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    @DisplayName("获取推荐图书无同类推荐 - 边界场景")
    void testGetRecommendationsNoCategoryBooks() {
        when(bookMapper.selectById(1L)).thenReturn(testBook);
        when(categoryMapper.selectList(null)).thenReturn(Arrays.asList(testCategory));
        when(bookMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                .thenAnswer(invocation -> {
                    Page<Book> page = invocation.getArgument(0);
                    page.setRecords(Collections.emptyList());
                    return page;
                });

        List<?> result = bookService.getRecommendations(1L, 6, null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
