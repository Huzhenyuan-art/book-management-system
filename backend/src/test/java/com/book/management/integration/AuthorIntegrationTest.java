package com.book.management.integration;

import com.book.management.BookManagementApplication;
import com.book.management.entity.Author;
import com.book.management.mapper.AuthorMapper;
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

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("作者模块集成测试")
@SpringBootTest(classes = BookManagementApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthorIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthorMapper authorMapper;

    private ObjectMapper objectMapper;
    private Author testAuthor;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        testAuthor = new Author();
        testAuthor.setName("集成测试作者");
        testAuthor.setNationality("中国");
        testAuthor.setBiography("集成测试作者简介");
        testAuthor.setBirthDate(LocalDateTime.of(1990, 1, 1, 0, 0));
    }

    @Test
    @DisplayName("查询作者列表 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testListAuthors() throws Exception {
        authorMapper.insert(testAuthor);

        mockMvc.perform(get("/api/authors/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(5));
    }

    @Test
    @DisplayName("分页查询作者 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testPageAuthors() throws Exception {
        mockMvc.perform(get("/api/authors/page")
                        .param("current", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records.length()").value(4))
                .andExpect(jsonPath("$.data.total").value(4));
    }

    @Test
    @DisplayName("分页查询作者带名称过滤 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testPageAuthorsWithNameFilter() throws Exception {
        mockMvc.perform(get("/api/authors/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("name", "余华"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.records[0].name").value("余华"));
    }

    @Test
    @DisplayName("分页查询作者名称过滤无结果 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testPageAuthorsWithNameFilterNoResult() throws Exception {
        mockMvc.perform(get("/api/authors/page")
                        .param("current", "1")
                        .param("size", "10")
                        .param("name", "不存在的作者"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(0));
    }

    @Test
    @DisplayName("根据ID查询作者 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetAuthorById() throws Exception {
        mockMvc.perform(get("/api/authors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("Bruce Eckel"));
    }

    @Test
    @DisplayName("根据ID查询不存在的作者 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testGetAuthorByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/authors/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("保存作者 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testSaveAuthor() throws Exception {
        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testAuthor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Author savedAuthor = authorMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Author>()
                        .eq(Author::getName, "集成测试作者"));
        assertNotNull(savedAuthor);
        assertEquals("集成测试作者", savedAuthor.getName());
        assertEquals("中国", savedAuthor.getNationality());
    }

    @Test
    @DisplayName("更新作者 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testUpdateAuthor() throws Exception {
        authorMapper.insert(testAuthor);
        Author savedAuthor = authorMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Author>()
                        .eq(Author::getName, "集成测试作者"));

        savedAuthor.setName("更新后的作者名");
        savedAuthor.setNationality("美国");

        mockMvc.perform(put("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(savedAuthor)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Author updatedAuthor = authorMapper.selectById(savedAuthor.getId());
        assertEquals("更新后的作者名", updatedAuthor.getName());
        assertEquals("美国", updatedAuthor.getNationality());
    }

    @Test
    @DisplayName("删除作者 - 成功场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteAuthor() throws Exception {
        authorMapper.insert(testAuthor);
        Author savedAuthor = authorMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Author>()
                        .eq(Author::getName, "集成测试作者"));
        Long authorId = savedAuthor.getId();

        mockMvc.perform(delete("/api/authors/" + authorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        Author deletedAuthor = authorMapper.selectById(authorId);
        assertNull(deletedAuthor);
    }

    @Test
    @DisplayName("删除不存在的作者 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testDeleteNonExistentAuthor() throws Exception {
        mockMvc.perform(delete("/api/authors/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("未授权访问 - 异常场景")
    void testUnauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/authors/list"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("分页查询作者边界页码 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testPageAuthorsBoundaryPage() throws Exception {
        mockMvc.perform(get("/api/authors/page")
                        .param("current", "100")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(0));
    }

    @Test
    @DisplayName("分页查询作者边界每页大小 - 边界场景")
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testPageAuthorsBoundarySize() throws Exception {
        mockMvc.perform(get("/api/authors/page")
                        .param("current", "1")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.total").value(4));
    }
}
