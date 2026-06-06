package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.dto.CommentDTO;
import com.book.management.entity.User;
import com.book.management.mapper.UserMapper;
import com.book.management.service.BookCommentService;
import com.book.management.vo.CommentVO;
import com.book.management.common.SecurityUtils;
import com.book.management.enums.UserRole;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/comments")
public class BookCommentController {

    private final BookCommentService bookCommentService;
    private final UserMapper userMapper;

    public BookCommentController(BookCommentService bookCommentService, UserMapper userMapper) {
        this.bookCommentService = bookCommentService;
        this.userMapper = userMapper;
    }

    private User getCurrentUser() {
        return SecurityUtils.getCurrentUser(userMapper);
    }

    @GetMapping("/page")
    public Result<Page<CommentVO>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long bookId) {
        User user = getCurrentUser();
        return Result.success(bookCommentService.page(current, size, bookId, user.getId()));
    }

    @PostMapping
    public Result<Void> add(@Valid @RequestBody CommentDTO dto) {
        User user = getCurrentUser();
        bookCommentService.addComment(user.getId(), dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        User user = getCurrentUser();
        boolean isAdmin = SecurityUtils.isCurrentUserAdmin(userMapper);
        try {
            bookCommentService.deleteComment(user.getId(), id, isAdmin);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
        return Result.success();
    }

    @PostMapping("/like/{id}")
    public Result<Void> toggleLike(@PathVariable Long id) {
        User user = getCurrentUser();
        try {
            bookCommentService.toggleLike(user.getId(), id);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
        return Result.success();
    }
}
