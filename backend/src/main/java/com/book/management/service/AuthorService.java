package com.book.management.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.Author;

import java.util.List;

public interface AuthorService {
    List<Author> list();
    Page<Author> page(Integer current, Integer size, String name);
    Author getById(Long id);
    void save(Author author);
    void update(Author author);
    void delete(Long id);
}
