package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.Author;
import com.book.management.mapper.AuthorMapper;
import com.book.management.service.AuthorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AuthorServiceImpl implements AuthorService {

    private final AuthorMapper authorMapper;

    public AuthorServiceImpl(AuthorMapper authorMapper) {
        this.authorMapper = authorMapper;
    }

    @Override
    public List<Author> list() {
        return authorMapper.selectList(new LambdaQueryWrapper<Author>().orderByAsc(Author::getId));
    }

    @Override
    public Page<Author> page(Integer current, Integer size, String name) {
        Page<Author> page = new Page<>(current, size);
        LambdaQueryWrapper<Author> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(name), Author::getName, name);
        queryWrapper.orderByDesc(Author::getCreateTime);
        return authorMapper.selectPage(page, queryWrapper);
    }

    @Override
    public Author getById(Long id) {
        return authorMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Author author) {
        authorMapper.insert(author);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Author author) {
        authorMapper.updateById(author);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        authorMapper.deleteById(id);
    }
}
