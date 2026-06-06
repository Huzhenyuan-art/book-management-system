package com.book.management.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.Author;
import com.book.management.mapper.AuthorMapper;
import com.book.management.service.impl.AuthorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("作者服务单元测试")
@ExtendWith(MockitoExtension.class)
class AuthorServiceTest {

    @Mock
    private AuthorMapper authorMapper;

    @InjectMocks
    private AuthorServiceImpl authorService;

    private Author testAuthor;

    @BeforeEach
    void setUp() {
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
    @DisplayName("查询所有作者列表 - 成功场景")
    void testList() {
        Author author2 = new Author();
        author2.setId(2L);
        author2.setName("作者2");
        List<Author> expectedList = Arrays.asList(testAuthor, author2);

        when(authorMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(expectedList);

        List<Author> result = authorService.list();

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("测试作者", result.get(0).getName());
        verify(authorMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("查询空作者列表 - 边界场景")
    void testListEmpty() {
        when(authorMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Arrays.asList());

        List<Author> result = authorService.list();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(authorMapper, times(1)).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("分页查询作者 - 成功场景")
    void testPage() {
        Page<Author> expectedPage = new Page<>(1, 10);
        expectedPage.setRecords(Arrays.asList(testAuthor));
        expectedPage.setTotal(1L);

        when(authorMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(expectedPage);

        Page<Author> result = authorService.page(1, 10, "测试");

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        assertEquals("测试作者", result.getRecords().get(0).getName());
        verify(authorMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("分页查询无名称过滤 - 边界场景")
    void testPageWithoutName() {
        Page<Author> expectedPage = new Page<>(1, 10);
        expectedPage.setRecords(Arrays.asList(testAuthor));

        when(authorMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(expectedPage);

        Page<Author> result = authorService.page(1, 10, null);

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        verify(authorMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("分页查询空名称过滤 - 边界场景")
    void testPageWithEmptyName() {
        Page<Author> expectedPage = new Page<>(1, 10);
        expectedPage.setRecords(Arrays.asList(testAuthor));

        when(authorMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(expectedPage);

        Page<Author> result = authorService.page(1, 10, "");

        assertNotNull(result);
        assertEquals(1, result.getRecords().size());
        verify(authorMapper, times(1)).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("根据ID查询作者 - 成功场景")
    void testGetById() {
        when(authorMapper.selectById(1L)).thenReturn(testAuthor);

        Author result = authorService.getById(1L);

        assertNotNull(result);
        assertEquals("测试作者", result.getName());
        verify(authorMapper, times(1)).selectById(1L);
    }

    @Test
    @DisplayName("根据ID查询不存在的作者 - 边界场景")
    void testGetByIdNotFound() {
        when(authorMapper.selectById(999L)).thenReturn(null);

        Author result = authorService.getById(999L);

        assertNull(result);
        verify(authorMapper, times(1)).selectById(999L);
    }

    @Test
    @DisplayName("保存作者 - 成功场景")
    void testSave() {
        when(authorMapper.insert(any(Author.class))).thenReturn(1);

        assertDoesNotThrow(() -> authorService.save(testAuthor));

        ArgumentCaptor<Author> authorCaptor = ArgumentCaptor.forClass(Author.class);
        verify(authorMapper, times(1)).insert(authorCaptor.capture());
        assertEquals("测试作者", authorCaptor.getValue().getName());
    }

    @Test
    @DisplayName("保存作者抛出异常 - 异常场景")
    void testSaveThrowsException() {
        when(authorMapper.insert(any(Author.class))).thenThrow(new RuntimeException("数据库错误"));

        assertThrows(RuntimeException.class, () -> authorService.save(testAuthor));
        verify(authorMapper, times(1)).insert(any(Author.class));
    }

    @Test
    @DisplayName("更新作者 - 成功场景")
    void testUpdate() {
        when(authorMapper.updateById(any(Author.class))).thenReturn(1);

        assertDoesNotThrow(() -> authorService.update(testAuthor));

        ArgumentCaptor<Author> authorCaptor = ArgumentCaptor.forClass(Author.class);
        verify(authorMapper, times(1)).updateById(authorCaptor.capture());
        assertEquals("测试作者", authorCaptor.getValue().getName());
    }

    @Test
    @DisplayName("更新作者抛出异常 - 异常场景")
    void testUpdateThrowsException() {
        when(authorMapper.updateById(any(Author.class))).thenThrow(new RuntimeException("数据库错误"));

        assertThrows(RuntimeException.class, () -> authorService.update(testAuthor));
        verify(authorMapper, times(1)).updateById(any(Author.class));
    }

    @Test
    @DisplayName("删除作者 - 成功场景")
    void testDelete() {
        when(authorMapper.deleteById(1L)).thenReturn(1);

        assertDoesNotThrow(() -> authorService.delete(1L));

        verify(authorMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("删除不存在的作者 - 边界场景")
    void testDeleteNotFound() {
        when(authorMapper.deleteById(999L)).thenReturn(0);

        assertDoesNotThrow(() -> authorService.delete(999L));

        verify(authorMapper, times(1)).deleteById(999L);
    }

    @Test
    @DisplayName("删除作者抛出异常 - 异常场景")
    void testDeleteThrowsException() {
        when(authorMapper.deleteById(1L)).thenThrow(new RuntimeException("数据库错误"));

        assertThrows(RuntimeException.class, () -> authorService.delete(1L));
        verify(authorMapper, times(1)).deleteById(1L);
    }
}
