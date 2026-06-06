package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.GlobalExceptionHandler;
import com.book.management.entity.Author;
import com.book.management.service.AuthorService;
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

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("作者控制器单元测试")
@ExtendWith(MockitoExtension.class)
class AuthorControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthorService authorService;

    @InjectMocks
    private AuthorController authorController;

    private Author testAuthor;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        mockMvc = MockMvcBuilders.standaloneSetup(authorController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        testAuthor = new Author();
        testAuthor.setId(1L);
        testAuthor.setName("测试作者");
        testAuthor.setNationality("中国");
        testAuthor.setBiography("测试简介");
        testAuthor.setBirthDate(LocalDateTime.of(1990, 1, 1, 0, 0));
        testAuthor.setCreateTime(LocalDateTime.now());
        testAuthor.setUpdateTime(LocalDateTime.now());
    }

    @Test
    @DisplayName("查询作者列表 - 成功场景")
    void testList() throws Exception {
        Author author2 = new Author();
        author2.setId(2L);
        author2.setName("作者2");
        List<Author> authors = Arrays.asList(testAuthor, author2);

        when(authorService.list()).thenReturn(authors);

        mockMvc.perform(get("/api/authors/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[0].name").value("测试作者"))
                .andExpect(jsonPath("$.data[1].name").value("作者2"));

        verify(authorService, times(1)).list();
    }

    @Test
    @DisplayName("查询空作者列表 - 边界场景")
    void testListEmpty() throws Exception {
        when(authorService.list()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/authors/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(0));

        verify(authorService, times(1)).list();
    }

    @Test
    @DisplayName("分页查询作者 - 成功场景")
    void testPage() throws Exception {
        Page<Author> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testAuthor));
        page.setTotal(1L);

        when(authorService.page(1, 10, "测试")).thenReturn(page);

        mockMvc.perform(get("/api/authors/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("name", "测试"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.records[0].name").value("测试作者"))
                .andExpect(jsonPath("$.data.total").value(1));

        verify(authorService, times(1)).page(1, 10, "测试");
    }

    @Test
    @DisplayName("分页查询作者使用默认参数 - 边界场景")
    void testPageWithDefaultParams() throws Exception {
        Page<Author> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(testAuthor));

        when(authorService.page(1, 10, null)).thenReturn(page);

        mockMvc.perform(get("/api/authors/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(1));

        verify(authorService, times(1)).page(1, 10, null);
    }

    @Test
    @DisplayName("根据ID查询作者 - 成功场景")
    void testGetById() throws Exception {
        when(authorService.getById(1L)).thenReturn(testAuthor);

        mockMvc.perform(get("/api/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("测试作者"))
                .andExpect(jsonPath("$.data.nationality").value("中国"));

        verify(authorService, times(1)).getById(1L);
    }

    @Test
    @DisplayName("根据ID查询不存在的作者 - 边界场景")
    void testGetByIdNotFound() throws Exception {
        when(authorService.getById(999L)).thenReturn(null);

        mockMvc.perform(get("/api/authors/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());

        verify(authorService, times(1)).getById(999L);
    }

    @Test
    @DisplayName("保存作者 - 成功场景")
    void testSave() throws Exception {
        doNothing().when(authorService).save(any(Author.class));

        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAuthor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"));

        verify(authorService, times(1)).save(any(Author.class));
    }

    @Test
    @DisplayName("保存作者抛出异常 - 异常场景")
    void testSaveThrowsException() throws Exception {
        doThrow(new RuntimeException("保存失败")).when(authorService).save(any(Author.class));

        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAuthor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("服务器内部错误: 保存失败"));

        verify(authorService, times(1)).save(any(Author.class));
    }

    @Test
    @DisplayName("更新作者 - 成功场景")
    void testUpdate() throws Exception {
        doNothing().when(authorService).update(any(Author.class));

        testAuthor.setName("更新后的作者");
        mockMvc.perform(put("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAuthor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(authorService, times(1)).update(any(Author.class));
    }

    @Test
    @DisplayName("更新作者抛出异常 - 异常场景")
    void testUpdateThrowsException() throws Exception {
        doThrow(new RuntimeException("更新失败")).when(authorService).update(any(Author.class));

        mockMvc.perform(put("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAuthor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("服务器内部错误: 更新失败"));

        verify(authorService, times(1)).update(any(Author.class));
    }

    @Test
    @DisplayName("删除作者 - 成功场景")
    void testDelete() throws Exception {
        doNothing().when(authorService).delete(1L);

        mockMvc.perform(delete("/api/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(authorService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("删除作者抛出异常 - 异常场景")
    void testDeleteThrowsException() throws Exception {
        doThrow(new RuntimeException("删除失败")).when(authorService).delete(1L);

        mockMvc.perform(delete("/api/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("服务器内部错误: 删除失败"));

        verify(authorService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("保存作者请求体为空 - 边界场景")
    void testSaveWithEmptyBody() throws Exception {
        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("保存作者请求体格式错误 - 异常场景")
    void testSaveWithInvalidJson() throws Exception {
        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}
