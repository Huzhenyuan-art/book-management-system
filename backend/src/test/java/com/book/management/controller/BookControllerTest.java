package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.GlobalExceptionHandler;
import com.book.management.entity.Book;
import com.book.management.service.BookService;
import com.book.management.vo.BookRecommendVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("图书控制器单元测试")
@ExtendWith(MockitoExtension.class)
class BookControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BookService bookService;

    @InjectMocks
    private BookController bookController;

    private Book testBook;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(bookController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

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
    void testGetPage() throws Exception {
        Page<Book> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testBook));
        page.setTotal(1L);

        when(bookService.getPage(eq(1), eq(10), any(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("keyword", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("Java编程思想"));

        verify(bookService, times(1)).getPage(eq(1), eq(10), eq("Java"),
                any(), any(), any(), any(), any(), any(), any(), any(),
                any(), any(), any());
    }

    @Test
    @DisplayName("分页查询图书使用所有参数 - 边界场景")
    void testGetPageWithAllParams() throws Exception {
        Page<Book> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testBook));

        when(bookService.getPage(eq(1), eq(10), eq("Java"), eq("编程"),
                eq("Bruce"), eq("机械工业"), eq("9787111213826"),
                eq(1L), eq(0), eq(100), any(), any(),
                eq("title"), eq("asc"))).thenReturn(page);

        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("keyword", "Java")
                        .param("title", "编程")
                        .param("author", "Bruce")
                        .param("publisher", "机械工业")
                        .param("isbn", "9787111213826")
                        .param("categoryId", "1")
                        .param("stockMin", "0")
                        .param("stockMax", "100")
                        .param("sortField", "title")
                        .param("sortOrder", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(bookService, times(1)).getPage(eq(1), eq(10), eq("Java"),
                eq("编程"), eq("Bruce"), eq("机械工业"), eq("9787111213826"),
                eq(1L), eq(0), eq(100), any(), any(),
                eq("title"), eq("asc"));
    }

    @Test
    @DisplayName("分页查询图书抛出异常 - 异常场景")
    void testGetPageThrowsException() throws Exception {
        when(bookService.getPage(anyInt(), anyInt(), any(), any(), any(), any(),
                any(), any(), any(), any(), any(), any(), any(), any()))
                .thenThrow(new IllegalArgumentException("参数错误"));

        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("参数错误"));
    }

    @Test
    @DisplayName("校验有效ISBN - 成功场景")
    void testValidateIsbnValid() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        result.put("isbn", "9787111213826");

        when(bookService.validateIsbn("9787111213826")).thenReturn(result);

        mockMvc.perform(get("/api/books/validate-isbn")
                        .param("isbn", "9787111213826"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.valid").value(true))
                .andExpect(jsonPath("$.data.isbn").value("9787111213826"));

        verify(bookService, times(1)).validateIsbn("9787111213826");
    }

    @Test
    @DisplayName("校验无效ISBN - 异常场景")
    void testValidateIsbnInvalid() throws Exception {
        Map<String, Object> result = new HashMap<>();
        result.put("valid", false);
        result.put("isbn", "invalid");
        result.put("message", "ISBN格式不正确");

        when(bookService.validateIsbn("invalid")).thenReturn(result);

        mockMvc.perform(get("/api/books/validate-isbn")
                        .param("isbn", "invalid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.valid").value(false))
                .andExpect(jsonPath("$.data.message").value("ISBN格式不正确"));
    }

    @Test
    @DisplayName("生成条码 - 成功场景")
    void testGenerateBarcode() throws Exception {
        Map<String, String> result = new HashMap<>();
        result.put("barcode", "BC123456");

        when(bookService.generateBarcode()).thenReturn(result);

        mockMvc.perform(get("/api/books/generate-barcode"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.barcode").value("BC123456"));

        verify(bookService, times(1)).generateBarcode();
    }

    @Test
    @DisplayName("保存图书 - 成功场景")
    void testSave() throws Exception {
        doNothing().when(bookService).save(any(Book.class));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(bookService, times(1)).save(any(Book.class));
    }

    @Test
    @DisplayName("保存图书参数校验失败 - 异常场景")
    void testSaveValidationError() throws Exception {
        testBook.setIsbn("");
        testBook.setTitle("");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("保存图书ISBN无效 - 异常场景")
    void testSaveInvalidIsbn() throws Exception {
        doThrow(new IllegalArgumentException("ISBN格式不正确"))
                .when(bookService).save(any(Book.class));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("ISBN格式不正确"));
    }

    @Test
    @DisplayName("更新图书 - 成功场景")
    void testUpdate() throws Exception {
        doNothing().when(bookService).update(any(Book.class));

        testBook.setTitle("更新后的书名");
        mockMvc.perform(put("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(bookService, times(1)).update(any(Book.class));
    }

    @Test
    @DisplayName("更新图书抛出异常 - 异常场景")
    void testUpdateThrowsException() throws Exception {
        doThrow(new IllegalArgumentException("更新失败"))
                .when(bookService).update(any(Book.class));

        mockMvc.perform(put("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("更新失败"));
    }

    @Test
    @DisplayName("删除图书 - 成功场景")
    void testDelete() throws Exception {
        doNothing().when(bookService).delete(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(bookService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("删除图书有借阅记录 - 异常场景")
    void testDeleteWithBorrowRecords() throws Exception {
        doThrow(new IllegalArgumentException("该图书已有借阅记录，无法删除"))
                .when(bookService).delete(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("该图书已有借阅中记录，无法删除"));
    }

    @Test
    @DisplayName("根据ID查询图书 - 成功场景")
    void testGetById() throws Exception {
        when(bookService.getById(1L)).thenReturn(testBook);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("Java编程思想"))
                .andExpect(jsonPath("$.data.isbn").value("9787111213826"));

        verify(bookService, times(1)).getById(1L);
    }

    @Test
    @DisplayName("根据ID查询图书不存在 - 边界场景")
    void testGetByIdNotFound() throws Exception {
        when(bookService.getById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("获取推荐图书 - 成功场景")
    void testGetRecommendations() throws Exception {
        BookRecommendVO recommendVO = new BookRecommendVO();
        recommendVO.setId(2L);
        recommendVO.setTitle("Java核心技术");
        recommendVO.setAuthor("Cay S. Horstmann");
        recommendVO.setCategoryName("计算机科学");
        recommendVO.setRecommendReason("同类推荐");
        List<BookRecommendVO> recommendations = Arrays.asList(recommendVO);

        when(bookService.getRecommendations(1L, 6, null)).thenReturn(recommendations);

        mockMvc.perform(get("/api/books/1/recommendations")
                        .param("limit", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].title").value("Java核心技术"))
                .andExpect(jsonPath("$.data[0].recommendReason").value("同类推荐"));

        verify(bookService, times(1)).getRecommendations(1L, 6, null);
    }

    @Test
    @DisplayName("获取推荐图书带历史记录 - 边界场景")
    void testGetRecommendationsWithHistory() throws Exception {
        BookRecommendVO recommendVO = new BookRecommendVO();
        recommendVO.setId(2L);
        recommendVO.setTitle("Java核心技术");
        recommendVO.setRecommendReason("浏览历史");
        List<BookRecommendVO> recommendations = Arrays.asList(recommendVO);

        when(bookService.getRecommendations(1L, 6, "2,3,4")).thenReturn(recommendations);

        mockMvc.perform(get("/api/books/1/recommendations")
                        .param("limit", "6")
                        .param("historyIds", "2,3,4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].recommendReason").value("浏览历史"));

        verify(bookService, times(1)).getRecommendations(1L, 6, "2,3,4");
    }

    @Test
    @DisplayName("获取推荐图书不存在 - 异常场景")
    void testGetRecommendationsNotFound() throws Exception {
        when(bookService.getRecommendations(999L, 6, null))
                .thenThrow(new IllegalArgumentException("图书不存在"));

        mockMvc.perform(get("/api/books/999/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("图书不存在"));
    }

    @Test
    @DisplayName("保存图书库存为0 - 边界场景")
    void testSaveWithZeroStock() throws Exception {
        testBook.setStock(0);
        doNothing().when(bookService).save(any(Book.class));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("保存图书库存为负数 - 异常场景")
    void testSaveWithNegativeStock() throws Exception {
        testBook.setStock(-1);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
