package com.book.management.service;

import com.book.management.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> tree();
    List<Category> list();
    boolean save(Category category);
    boolean update(Category category);
    boolean delete(Long id);
    List<Category> getChildren(Long id);
}
