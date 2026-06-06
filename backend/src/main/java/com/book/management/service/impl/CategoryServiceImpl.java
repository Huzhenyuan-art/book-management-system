package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.entity.Category;
import com.book.management.mapper.CategoryMapper;
import com.book.management.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<Category> tree() {
        List<Category> allCategories = list();
        return buildTree(allCategories, null);
    }

    @Override
    public List<Category> list() {
        return categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Category category) {
        return categoryMapper.insert(category) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(Category category) {
        return categoryMapper.updateById(category) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        List<Long> allChildIds = getAllChildIds(id);
        allChildIds.add(id);
        for (Long categoryId : allChildIds) {
            categoryMapper.deleteById(categoryId);
        }
        return true;
    }

    @Override
    public List<Category> getChildren(Long id) {
        return categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, id)
                .orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId)
        );
    }

    private List<Category> buildTree(List<Category> allCategories, Long parentId) {
        return allCategories.stream()
            .filter(category -> {
                if (parentId == null) {
                    return category.getParentId() == null;
                }
                return parentId.equals(category.getParentId());
            })
            .peek(category -> {
                List<Category> children = buildTree(allCategories, category.getId());
                if (!children.isEmpty()) {
                    category.setChildren(children);
                }
            })
            .collect(Collectors.toList());
    }

    private List<Long> getAllChildIds(Long parentId) {
        List<Long> result = new ArrayList<>();
        List<Category> children = getChildren(parentId);
        for (Category child : children) {
            result.add(child.getId());
            result.addAll(getAllChildIds(child.getId()));
        }
        return result;
    }
}
