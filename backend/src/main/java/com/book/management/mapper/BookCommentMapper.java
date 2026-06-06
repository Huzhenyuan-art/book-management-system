package com.book.management.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.management.entity.BookComment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BookCommentMapper extends BaseMapper<BookComment> {
}
