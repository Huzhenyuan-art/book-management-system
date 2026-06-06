package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.SecurityUtils;
import com.book.management.converter.EntityConverter;
import com.book.management.dto.PointsChangeDTO;
import com.book.management.dto.ReviewDTO;
import com.book.management.entity.Book;
import com.book.management.entity.BorrowRecord;
import com.book.management.entity.User;
import com.book.management.enums.BorrowStatus;
import com.book.management.enums.PointsType;
import com.book.management.enums.UserRole;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.BorrowRecordMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.BorrowService;
import com.book.management.service.NotificationService;
import com.book.management.service.UserPointsService;
import com.book.management.vo.OverdueRecordVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BorrowServiceImpl implements BorrowService {

    private static final int DEFAULT_BORROW_DAYS = 30;
    private static final int RENEW_DAYS = 15;
    private static final int MAX_RENEW_COUNT = 2;

    private final BorrowRecordMapper borrowRecordMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;
    private final UserPointsService userPointsService;
    private final NotificationService notificationService;

    public BorrowServiceImpl(BorrowRecordMapper borrowRecordMapper,
                            BookMapper bookMapper,
                            UserMapper userMapper,
                            UserPointsService userPointsService,
                            NotificationService notificationService) {
        this.borrowRecordMapper = borrowRecordMapper;
        this.bookMapper = bookMapper;
        this.userMapper = userMapper;
        this.userPointsService = userPointsService;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkout(Long bookId) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        Book book = bookMapper.selectById(bookId);

        validateBookAvailable(book);
        validateNoExistingBorrow(user.getId(), bookId);

        BorrowRecord record = createBorrowRecord(user.getId(), bookId);
        borrowRecordMapper.insert(record);

        updateBookStock(book, -1);

        addBorrowPoints(user, book, record);

        notificationService.sendBorrowSuccess(user.getId(), bookId, record.getId());
    }

    private void validateBookAvailable(Book book) {
        if (book == null || book.getStock() <= 0) {
            throw new IllegalArgumentException("图书库存不足");
        }
    }

    private void validateNoExistingBorrow(Long userId, Long bookId) {
        Long count = borrowRecordMapper.selectCount(
                new LambdaQueryWrapper<BorrowRecord>()
                        .eq(BorrowRecord::getUserId, userId)
                        .eq(BorrowRecord::getBookId, bookId)
                        .eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode()));
        if (count > 0) {
            throw new IllegalArgumentException("您已借阅该图书且尚未归还");
        }
    }

    private BorrowRecord createBorrowRecord(Long userId, Long bookId) {
        BorrowRecord record = new BorrowRecord();
        record.setUserId(userId);
        record.setBookId(bookId);
        record.setBorrowTime(LocalDateTime.now());
        record.setDueTime(LocalDateTime.now().plusDays(DEFAULT_BORROW_DAYS));
        record.setStatus(BorrowStatus.BORROWED.getCode());
        record.setRenewCount(0);
        return record;
    }

    private void updateBookStock(Book book, int delta) {
        book.setStock(book.getStock() + delta);
        bookMapper.updateById(book);
    }

    private void addBorrowPoints(User user, Book book, BorrowRecord record) {
        PointsChangeDTO pointsDTO = new PointsChangeDTO();
        pointsDTO.setUserId(user.getId());
        pointsDTO.setPoints(10);
        pointsDTO.setType(PointsType.BORROW.getCode());
        pointsDTO.setSource("借阅图书：" + book.getTitle());
        pointsDTO.setRelatedId(record.getId());
        pointsDTO.setOperator(user.getUsername());
        userPointsService.addPoints(pointsDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        validateBorrowRecord(record);

        record.setStatus(BorrowStatus.RETURNED.getCode());
        record.setReturnTime(LocalDateTime.now());
        borrowRecordMapper.updateById(record);

        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            updateBookStock(book, 1);
        }

        addReturnPoints(record, book);
    }

    private void validateBorrowRecord(BorrowRecord record) {
        if (record == null || !BorrowStatus.BORROWED.getCode().equals(record.getStatus())) {
            throw new IllegalArgumentException("无效的借阅记录或已归还");
        }
    }

    private void addReturnPoints(BorrowRecord record, Book book) {
        String username = SecurityUtils.getCurrentUsername();
        PointsChangeDTO pointsDTO = new PointsChangeDTO();
        pointsDTO.setUserId(record.getUserId());
        pointsDTO.setPoints(5);
        pointsDTO.setType(PointsType.RETURN.getCode());
        pointsDTO.setSource("归还图书：" + (book != null ? book.getTitle() : "未知图书"));
        pointsDTO.setRelatedId(record.getId());
        pointsDTO.setOperator(username);
        userPointsService.addPoints(pointsDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void renewBook(Long recordId) {
        BorrowRecord record = borrowRecordMapper.selectById(recordId);
        User user = SecurityUtils.getCurrentUser(userMapper);

        validateRenewPermission(record, user);
        validateRenewCount(record);

        LocalDateTime currentDueTime = record.getDueTime() != null ?
                record.getDueTime() :
                record.getBorrowTime().plusDays(DEFAULT_BORROW_DAYS);
        record.setDueTime(currentDueTime.plusDays(RENEW_DAYS));
        record.setRenewCount(record.getRenewCount() == null ? 1 : record.getRenewCount() + 1);
        record.setLastRenewTime(LocalDateTime.now());
        borrowRecordMapper.updateById(record);
    }

    private void validateRenewPermission(BorrowRecord record, User user) {
        if (record == null || !BorrowStatus.BORROWED.getCode().equals(record.getStatus())) {
            throw new IllegalArgumentException("无效的借阅记录或已归还");
        }
        if (!record.getUserId().equals(user.getId()) && !UserRole.ADMIN.getCode().equals(user.getRole())) {
            throw new IllegalArgumentException("只能续借自己的借阅记录");
        }
    }

    private void validateRenewCount(BorrowRecord record) {
        if (record.getRenewCount() != null && record.getRenewCount() >= MAX_RENEW_COUNT) {
            throw new IllegalArgumentException("已达到最大续借次数（最多" + MAX_RENEW_COUNT + "次）");
        }
    }

    @Override
    public Page<OverdueRecordVO> getOverdueRecords(Integer current, Integer size,
                                                  Long userId, Integer minOverdueDays) {
        User currentUser = SecurityUtils.getCurrentUser(userMapper);
        LambdaQueryWrapper<BorrowRecord> queryWrapper = buildOverdueQueryWrapper(currentUser, userId);

        Page<BorrowRecord> page = new Page<>(current, size);
        Page<BorrowRecord> recordPage = borrowRecordMapper.selectPage(page, queryWrapper);

        List<OverdueRecordVO> voList = convertToOverdueRecordVOList(recordPage.getRecords());

        if (minOverdueDays != null) {
            voList = filterByMinOverdueDays(voList, minOverdueDays);
        }

        Page<OverdueRecordVO> resultPage = new Page<>(current, size, voList.size());
        resultPage.setRecords(voList);
        return resultPage;
    }

    private LambdaQueryWrapper<BorrowRecord> buildOverdueQueryWrapper(User currentUser, Long userId) {
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        if (!UserRole.ADMIN.getCode().equals(currentUser.getRole())) {
            queryWrapper.eq(BorrowRecord::getUserId, currentUser.getId());
        } else if (userId != null) {
            queryWrapper.eq(BorrowRecord::getUserId, userId);
        }
        queryWrapper.eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode())
                .isNotNull(BorrowRecord::getDueTime)
                .lt(BorrowRecord::getDueTime, LocalDateTime.now());
        return queryWrapper;
    }

    private List<OverdueRecordVO> convertToOverdueRecordVOList(List<BorrowRecord> records) {
        List<Long> userIds = records.stream()
                .map(BorrowRecord::getUserId)
                .distinct()
                .collect(Collectors.toList());
        List<Long> bookIds = records.stream()
                .map(BorrowRecord::getBookId)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Long, Book> bookMap = bookMapper.selectBatchIds(bookIds).stream()
                .collect(Collectors.toMap(Book::getId, b -> b));

        return EntityConverter.toOverdueRecordVOList(records, userMap, bookMap);
    }

    private List<OverdueRecordVO> filterByMinOverdueDays(List<OverdueRecordVO> voList,
                                                      Integer minOverdueDays) {
        return voList.stream()
                .filter(vo -> vo.getOverdueDays() >= minOverdueDays)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getOverdueCount() {
        User currentUser = SecurityUtils.getCurrentUser(userMapper);
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode())
                .isNotNull(BorrowRecord::getDueTime)
                .lt(BorrowRecord::getDueTime, LocalDateTime.now());

        if (!UserRole.ADMIN.getCode().equals(currentUser.getRole())) {
            queryWrapper.eq(BorrowRecord::getUserId, currentUser.getId());
        }

        Long overdueCount = borrowRecordMapper.selectCount(queryWrapper);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("overdueCount", overdueCount);
        result.put("isAdmin", UserRole.ADMIN.getCode().equals(currentUser.getRole()));
        return result;
    }

    @Override
    public List<BorrowRecord> getExpiringRecords(Integer days) {
        User currentUser = SecurityUtils.getCurrentUser(userMapper);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireThreshold = now.plusDays(days);
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode())
                .isNotNull(BorrowRecord::getDueTime)
                .ge(BorrowRecord::getDueTime, now)
                .le(BorrowRecord::getDueTime, expireThreshold)
                .eq(BorrowRecord::getUserId, currentUser.getId())
                .orderByAsc(BorrowRecord::getDueTime);
        return borrowRecordMapper.selectList(queryWrapper);
    }

    @Override
    public Page<BorrowRecord> getPage(Integer current, Integer size) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        Page<BorrowRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        if (!UserRole.ADMIN.getCode().equals(user.getRole())) {
            queryWrapper.eq(BorrowRecord::getUserId, user.getId());
        }
        queryWrapper.orderByDesc(BorrowRecord::getBorrowTime);
        return borrowRecordMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(Long recordId, ReviewDTO reviewDTO) {
        User user = SecurityUtils.getCurrentUser(userMapper);
        BorrowRecord record = borrowRecordMapper.selectById(recordId);

        validateReviewPermission(record, user);

        record.setRating(reviewDTO.getRating());
        record.setReview(reviewDTO.getReview());
        borrowRecordMapper.updateById(record);

        addReviewPoints(user, reviewDTO, recordId);
    }

    private void validateReviewPermission(BorrowRecord record, User user) {
        if (record == null) {
            throw new IllegalArgumentException("借阅记录不存在");
        }
        if (!record.getUserId().equals(user.getId())) {
            throw new IllegalArgumentException("只能评价自己的借阅记录");
        }
        if (!BorrowStatus.RETURNED.getCode().equals(record.getStatus())) {
            throw new IllegalArgumentException("只能评价已归还的图书");
        }
    }

    private void addReviewPoints(User user, ReviewDTO reviewDTO, Long recordId) {
        PointsChangeDTO pointsDTO = new PointsChangeDTO();
        pointsDTO.setUserId(user.getId());
        pointsDTO.setPoints(3);
        pointsDTO.setType(PointsType.REVIEW.getCode());
        pointsDTO.setSource("评价图书，评分：" + reviewDTO.getRating() + "星");
        pointsDTO.setRelatedId(recordId);
        pointsDTO.setOperator(user.getUsername());
        userPointsService.addPoints(pointsDTO);
    }

    @Override
    public List<BorrowRecord> getBookReviews(Long bookId) {
        return borrowRecordMapper.selectList(
                new LambdaQueryWrapper<BorrowRecord>()
                        .eq(BorrowRecord::getBookId, bookId)
                        .isNotNull(BorrowRecord::getRating)
                        .orderByDesc(BorrowRecord::getReturnTime));
    }
}
