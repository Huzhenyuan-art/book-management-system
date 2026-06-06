package com.book.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.management.entity.Author;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuthorMapper extends BaseMapper<Author> {
}
