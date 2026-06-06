package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.CommentDTO;
import com.book.management.vo.CommentVO;

public interface BookCommentService {
    Page<CommentVO> page(Integer current, Integer size, Long bookId, Long userId);
    void addComment(Long userId, CommentDTO dto);
    void deleteComment(Long userId, Long commentId, boolean isAdmin);
    void toggleLike(Long userId, Long commentId);
}
