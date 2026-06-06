package com.book.management.integration;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.BookManagementApplication;
import com.book.management.entity.Book;
import com.book.management.entity.BorrowRecord;
import com.book.management.enums.BorrowStatus;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.BorrowRecordMapper;
import com.book.management.utils.IsbnValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("图书模块集成测试")
@SpringBootTest(classes = BookManagementApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    private ObjectMapper objectMapper;
    private Book testBook;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        testBook = new Book();
        testBook.setIsbn(IsbnValidator.generateIsbn13());
        testBook.setBarcode("BC-INTEG-001");
        testBook.setTitle("集成测试图书");
        testBook.setAuthor("集成测试作者");
        testBook.setCategoryId(1L);
        testBook.setPublisher("集成测试出版社");
        testBook.setPublishDate(LocalDate.of(2024, 1, 1));
        testBook.setStock(10);
        testBook.setDescription("集成测试图书简介");
    }

    @Test
    @DisplayName("分页查询图书 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookPage() throws Exception {
        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records.length()").value(4))
                .andExpect(jsonPath("$.data.total").value(4));
    }

    @Test
    @DisplayName("分页查询图书带关键词过滤 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookPageWithKeyword() throws Exception {
        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("keyword", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("Java编程思想"));
    }

    @Test
    @DisplayName("分页查询图书带分类过滤 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookPageWithCategory() throws Exception {
        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("categoryId", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("Java编程思想"));
    }

    @Test
    @DisplayName("分页查询图书带库存范围过滤 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookPageWithStockRange() throws Exception {
        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("stockMin", "5")
                        .param("stockMax", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(3));
    }

    @Test
    @DisplayName("分页查询图书带排序 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookPageWithSort() throws Exception {
        mockMvc.perform(get("/api/books/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("sortField", "stock")
                        .param("sortOrder", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records[0].stock").value(5));
    }

    @Test
    @DisplayName("校验有效ISBN - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testValidateIsbnValid() throws Exception {
        mockMvc.perform(get("/api/books/validate-isbn")
                        .param("isbn", "9787111213826"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.valid").value(true));
    }

    @Test
    @DisplayName("校验无效ISBN - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testValidateIsbnInvalid() throws Exception {
        mockMvc.perform(get("/api/books/validate-isbn")
                        .param("isbn", "invalid"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.valid").value(false))
                .andExpect(jsonPath("$.data.message").exists());
    }

    @Test
    @DisplayName("生成条码 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGenerateBarcode() throws Exception {
        mockMvc.perform(get("/api/books/generate-barcode"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.barcode").exists())
                .andExpect(jsonPath("$.data.barcode").isNotEmpty());
    }

    @Test
    @DisplayName("保存图书 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveBook() throws Exception {
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Book savedBook = bookMapper.selectOne(
                new LambdaQueryWrapper<Book>().eq(Book::getTitle, "集成测试图书"));
        assertNotNull(savedBook);
        assertEquals("集成测试图书", savedBook.getTitle());
        assertEquals("集成测试作者", savedBook.getAuthor());
        assertEquals(10, savedBook.getStock());
        assertNotNull(savedBook.getBarcode());
    }

    @Test
    @DisplayName("保存图书自动生成条码 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveBookAutoGenerateBarcode() throws Exception {
        testBook.setBarcode("");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Book savedBook = bookMapper.selectOne(
                new LambdaQueryWrapper<Book>().eq(Book::getTitle, "集成测试图书"));
        assertNotNull(savedBook);
        assertNotNull(savedBook.getBarcode());
        assertFalse(savedBook.getBarcode().isEmpty());
    }

    @Test
    @DisplayName("保存图书无效ISBN - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveBookInvalidIsbn() throws Exception {
        testBook.setIsbn("invalid-isbn");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("ISBN格式不正确，请输入10位或13位数字"));
    }

    @Test
    @DisplayName("保存图书库存为0 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveBookZeroStock() throws Exception {
        testBook.setStock(0);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Book savedBook = bookMapper.selectOne(
                new LambdaQueryWrapper<Book>().eq(Book::getTitle, "集成测试图书"));
        assertNotNull(savedBook);
        assertEquals(0, savedBook.getStock());
    }

    @Test
    @DisplayName("保存图书库存为负数 - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveBookNegativeStock() throws Exception {
        testBook.setStock(-1);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("保存图书书名为空 - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveBookEmptyTitle() throws Exception {
        testBook.setTitle("");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("更新图书 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testUpdateBook() throws Exception {
        bookMapper.insert(testBook);
        Book savedBook = bookMapper.selectOne(
                new LambdaQueryWrapper<Book>().eq(Book::getTitle, "集成测试图书"));

        savedBook.setTitle("更新后的图书名");
        savedBook.setStock(20);

        mockMvc.perform(put("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(savedBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Book updatedBook = bookMapper.selectById(savedBook.getId());
        assertEquals("更新后的图书名", updatedBook.getTitle());
        assertEquals(20, updatedBook.getStock());
    }

    @Test
    @DisplayName("更新图书无效ISBN - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testUpdateBookInvalidIsbn() throws Exception {
        bookMapper.insert(testBook);
        Book savedBook = bookMapper.selectOne(
                new LambdaQueryWrapper<Book>().eq(Book::getTitle, "集成测试图书"));

        savedBook.setIsbn("invalid");

        mockMvc.perform(put("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(savedBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("ISBN格式不正确，请输入10位或13位数字"));
    }

    @Test
    @DisplayName("删除图书 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteBook() throws Exception {
        bookMapper.insert(testBook);
        Book savedBook = bookMapper.selectOne(
                new LambdaQueryWrapper<Book>().eq(Book::getTitle, "集成测试图书"));
        Long bookId = savedBook.getId();

        mockMvc.perform(delete("/api/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Book deletedBook = bookMapper.selectById(bookId);
        assertNull(deletedBook);
    }

    @Test
    @DisplayName("删除图书有借阅记录 - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteBookWithBorrowRecords() throws Exception {
        bookMapper.insert(testBook);
        Book savedBook = bookMapper.selectOne(
                new LambdaQueryWrapper<Book>().eq(Book::getTitle, "集成测试图书"));
        Long bookId = savedBook.getId();

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setUserId(1L);
        borrowRecord.setBookId(bookId);
        borrowRecord.setStatus(BorrowStatus.BORROWED.getCode());
        borrowRecord.setBorrowTime(LocalDateTime.now());
        borrowRecord.setDueTime(LocalDateTime.now().plusDays(30));
        borrowRecordMapper.insert(borrowRecord);

        mockMvc.perform(delete("/api/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("该图书已有" + BorrowStatus.BORROWED.getDescription() + "记录，无法删除"));

        Book existingBook = bookMapper.selectById(bookId);
        assertNotNull(existingBook);
    }

    @Test
    @DisplayName("根据ID查询图书 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookById() throws Exception {
        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("Java编程思想"))
                .andExpect(jsonPath("$.data.isbn").value("9787111213826"));
    }

    @Test
    @DisplayName("根据ID查询不存在的图书 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("获取推荐图书 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetRecommendations() throws Exception {
        mockMvc.perform(get("/api/books/1/recommendations")
                        .param("limit", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("获取推荐图书不存在 - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetRecommendationsNotFound() throws Exception {
        mockMvc.perform(get("/api/books/999/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("图书不存在"));
    }

    @Test
    @DisplayName("未授权访问 - 异常场景")
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/books/page"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("分页查询图书边界页码 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetBookPageBoundaryPage() throws Exception {
        mockMvc.perform(get("/api/books/page")
                        .param("current", "100")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(0));
    }

    @Test
    @DisplayName("保存图书ISBN重复 - 异常场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveBookDuplicateIsbn() throws Exception {
        testBook.setIsbn("9787111213826");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testBook)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("ISBN号已存在"));
    }
}
