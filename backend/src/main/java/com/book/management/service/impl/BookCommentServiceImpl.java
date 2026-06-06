package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.CommentDTO;
import com.book.management.entity.BookComment;
import com.book.management.entity.Book;
import com.book.management.entity.CommentLike;
import com.book.management.entity.User;
import com.book.management.mapper.BookCommentMapper;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.CommentLikeMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.BookCommentService;
import com.book.management.vo.CommentVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class BookCommentServiceImpl implements BookCommentService {

    private final BookCommentMapper bookCommentMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final UserMapper userMapper;
    private final BookMapper bookMapper;

    public BookCommentServiceImpl(BookCommentMapper bookCommentMapper,
                                  CommentLikeMapper commentLikeMapper,
                                  UserMapper userMapper,
                                  BookMapper bookMapper) {
        this.bookCommentMapper = bookCommentMapper;
        this.commentLikeMapper = commentLikeMapper;
        this.userMapper = userMapper;
        this.bookMapper = bookMapper;
    }

    @Override
    public Page<CommentVO> page(Integer current, Integer size, Long bookId, Long userId) {
        Page<BookComment> commentPage = new Page<>(current, size);
        LambdaQueryWrapper<BookComment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(bookId != null, BookComment::getBookId, bookId);
        queryWrapper.orderByDesc(BookComment::getCreateTime);
        bookCommentMapper.selectPage(commentPage, queryWrapper);

        Page<CommentVO> voPage = new Page<>(commentPage.getCurrent(), commentPage.getSize(), commentPage.getTotal());
        List<BookComment> records = commentPage.getRecords();
        if (records.isEmpty()) {
            voPage.setRecords(List.of());
            return voPage;
        }

        Set<Long> userIds = records.stream().map(BookComment::getUserId).collect(Collectors.toSet());
        Set<Long> bookIds = records.stream().map(BookComment::getBookId).collect(Collectors.toSet());

        List<User> users = userMapper.selectBatchIds(userIds);
        java.util.Map<Long, User> userMap = users.stream().collect(Collectors.toMap(User::getId, u -> u));

        List<Book> books = bookMapper.selectBatchIds(bookIds);
        java.util.Map<Long, Book> bookMap = books.stream().collect(Collectors.toMap(Book::getId, b -> b));

        Set<Long> commentIds = records.stream().map(BookComment::getId).collect(Collectors.toSet());
        Set<Long> likedCommentIds = Set.of();
        if (userId != null && !commentIds.isEmpty()) {
            List<CommentLike> likes = commentLikeMapper.selectList(
                    new LambdaQueryWrapper<CommentLike>()
                            .eq(CommentLike::getUserId, userId)
                            .in(CommentLike::getCommentId, commentIds)
            );
            likedCommentIds = likes.stream().map(CommentLike::getCommentId).collect(Collectors.toSet());
        }

        Set<Long> finalLikedCommentIds = likedCommentIds;
        List<CommentVO> voList = records.stream().map(comment -> {
            CommentVO vo = new CommentVO();
            vo.setId(comment.getId());
            vo.setBookId(comment.getBookId());
            vo.setUserId(comment.getUserId());
            vo.setContent(comment.getContent());
            vo.setRating(comment.getRating());
            vo.setLikeCount(comment.getLikeCount());
            vo.setCreateTime(comment.getCreateTime());
            vo.setLiked(finalLikedCommentIds.contains(comment.getId()));

            User user = userMap.get(comment.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setNickname(user.getNickname());
            }

            Book book = bookMap.get(comment.getBookId());
            if (book != null) {
                vo.setBookTitle(book.getTitle());
            }

            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addComment(Long userId, CommentDTO dto) {
        BookComment comment = new BookComment();
        comment.setBookId(dto.getBookId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setRating(dto.getRating());
        comment.setLikeCount(0);
        bookCommentMapper.insert(comment);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long userId, Long commentId, boolean isAdmin) {
        BookComment comment = bookCommentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }
        if (!isAdmin && !comment.getUserId().equals(userId)) {
            throw new RuntimeException("无权删除此评论");
        }

        commentLikeMapper.delete(new LambdaQueryWrapper<CommentLike>().eq(CommentLike::getCommentId, commentId));
        bookCommentMapper.deleteById(commentId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleLike(Long userId, Long commentId) {
        BookComment comment = bookCommentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        CommentLike existing = commentLikeMapper.selectOne(
                new LambdaQueryWrapper<CommentLike>()
                        .eq(CommentLike::getCommentId, commentId)
                        .eq(CommentLike::getUserId, userId)
        );

        if (existing != null) {
            commentLikeMapper.deleteById(existing.getId());
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
        } else {
            CommentLike like = new CommentLike();
            like.setCommentId(commentId);
            like.setUserId(userId);
            commentLikeMapper.insert(like);
            comment.setLikeCount(comment.getLikeCount() + 1);
        }

        bookCommentMapper.updateById(comment);
    }
}
