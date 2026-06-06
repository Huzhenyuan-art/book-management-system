package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.management.entity.Book;
import com.book.management.entity.BorrowRecord;
import com.book.management.entity.SysNotification;
import com.book.management.entity.User;
import com.book.management.enums.BorrowStatus;
import com.book.management.enums.NotificationType;
import com.book.management.enums.UserRole;
import com.book.management.mapper.BookMapper;
import com.book.management.mapper.BorrowRecordMapper;
import com.book.management.mapper.SysNotificationMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.NotificationService;
import com.book.management.vo.NotificationVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl extends ServiceImpl<SysNotificationMapper, SysNotification> implements NotificationService {

    private static final int UNREAD = 0;
    private static final int READ = 1;
    private static final String RELATED_TYPE_BOOK = "BOOK";
    private static final String RELATED_TYPE_BORROW_RECORD = "BORROW_RECORD";
    private static final String RELATED_TYPE_RESERVATION = "RESERVATION";

    private final SysNotificationMapper notificationMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;
    private final BorrowRecordMapper borrowRecordMapper;

    public NotificationServiceImpl(SysNotificationMapper notificationMapper,
                                   BookMapper bookMapper,
                                   UserMapper userMapper,
                                   BorrowRecordMapper borrowRecordMapper) {
        this.notificationMapper = notificationMapper;
        this.bookMapper = bookMapper;
        this.userMapper = userMapper;
        this.borrowRecordMapper = borrowRecordMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendNotification(Long userId, String title, String content, String type, String relatedType, Long relatedId) {
        SysNotification notification = buildNotification(userId, title, content, type, relatedType, relatedId, LocalDateTime.now());
        notificationMapper.insert(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendBatchNotification(List<Long> userIds, String title, String content, String type, String relatedType, Long relatedId) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        List<SysNotification> notifications = userIds.stream()
                .map(userId -> buildNotification(userId, title, content, type, relatedType, relatedId, now))
                .collect(Collectors.toList());
        saveBatch(notifications);
    }

    @Override
    public Page<NotificationVO> getNotificationPage(Long userId, Integer current, Integer size, Integer isRead, String type) {
        Page<SysNotification> page = new Page<>(current, size);
        LambdaQueryWrapper<SysNotification> queryWrapper = buildNotificationQueryWrapper(userId, isRead, type);
        Page<SysNotification> notificationPage = notificationMapper.selectPage(page, queryWrapper);

        Map<Long, Book> bookMap = queryBookMapForNotifications(notificationPage.getRecords());
        List<NotificationVO> voList = convertToNotificationVOList(notificationPage.getRecords(), bookMap);

        Page<NotificationVO> resultPage = new Page<>(current, size, notificationPage.getTotal());
        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    public long getUnreadCount(Long userId) {
        LambdaQueryWrapper<SysNotification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getIsRead, UNREAD);
        return notificationMapper.selectCount(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Long userId, Long notificationId) {
        SysNotification notification = notificationMapper.selectById(notificationId);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return false;
        }
        if (notification.getIsRead() == READ) {
            return true;
        }
        notification.setIsRead(READ);
        notification.setReadTime(LocalDateTime.now());
        notificationMapper.updateById(notification);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAllAsRead(Long userId) {
        LambdaQueryWrapper<SysNotification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysNotification::getUserId, userId)
                .eq(SysNotification::getIsRead, UNREAD);
        List<SysNotification> unreadList = notificationMapper.selectList(queryWrapper);
        if (unreadList.isEmpty()) {
            return true;
        }
        LocalDateTime now = LocalDateTime.now();
        for (SysNotification notification : unreadList) {
            notification.setIsRead(READ);
            notification.setReadTime(now);
        }
        updateBatchById(unreadList);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteNotification(Long userId, Long notificationId) {
        SysNotification notification = notificationMapper.selectById(notificationId);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return false;
        }
        notificationMapper.deleteById(notificationId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendBorrowDueReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime threeDaysLater = now.plusDays(3);

        List<BorrowRecord> expiringRecords = findExpiringBorrowRecords(now, threeDaysLater);
        if (expiringRecords.isEmpty()) {
            return;
        }

        Map<Long, Book> bookMap = queryBookMapForBorrowRecords(expiringRecords);
        Set<Long> existingNotificationRecordIds = findExistingDueReminderRecordIds(expiringRecords, now);

        List<SysNotification> notifications = buildDueReminderNotifications(expiringRecords, bookMap, existingNotificationRecordIds, now);
        if (!notifications.isEmpty()) {
            saveBatch(notifications);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendReservationSuccess(Long userId, Long bookId, Long reservationId) {
        Book book = bookMapper.selectById(bookId);
        String bookTitle = book != null ? book.getTitle() : "未知图书";
        String content = String.format("您已成功预约《%s》，请在7天内前往借阅，逾期预约将自动取消。", bookTitle);
        sendNotification(
                userId,
                "预约成功通知",
                content,
                NotificationType.RESERVATION_SUCCESS.getCode(),
                RELATED_TYPE_RESERVATION,
                reservationId
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendBorrowSuccess(Long userId, Long bookId, Long borrowRecordId) {
        Book book = bookMapper.selectById(bookId);
        String bookTitle = book != null ? book.getTitle() : "未知图书";
        String content = String.format("您已成功借阅《%s》，借阅期限30天，请按时归还。", bookTitle);
        sendNotification(
                userId,
                "借阅成功通知",
                content,
                NotificationType.BORROW_SUCCESS.getCode(),
                RELATED_TYPE_BORROW_RECORD,
                borrowRecordId
        );
    }

    private SysNotification buildNotification(Long userId, String title, String content, String type,
                                              String relatedType, Long relatedId, LocalDateTime createTime) {
        SysNotification notification = new SysNotification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRelatedType(relatedType);
        notification.setRelatedId(relatedId);
        notification.setIsRead(UNREAD);
        notification.setCreateTime(createTime);
        return notification;
    }

    private LambdaQueryWrapper<SysNotification> buildNotificationQueryWrapper(Long userId, Integer isRead, String type) {
        LambdaQueryWrapper<SysNotification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysNotification::getUserId, userId);
        if (isRead != null) {
            queryWrapper.eq(SysNotification::getIsRead, isRead);
        }
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq(SysNotification::getType, type);
        }
        queryWrapper.orderByDesc(SysNotification::getCreateTime);
        return queryWrapper;
    }

    private Map<Long, Book> queryBookMapForNotifications(List<SysNotification> notifications) {
        List<Long> bookIds = new ArrayList<>();
        for (SysNotification notification : notifications) {
            if (RELATED_TYPE_BOOK.equals(notification.getRelatedType()) && notification.getRelatedId() != null) {
                bookIds.add(notification.getRelatedId());
            }
        }
        return bookIds.isEmpty() ? Map.of() :
                bookMapper.selectBatchIds(bookIds).stream()
                        .collect(Collectors.toMap(Book::getId, book -> book));
    }

    private List<NotificationVO> convertToNotificationVOList(List<SysNotification> notifications, Map<Long, Book> bookMap) {
        return notifications.stream().map(notification -> {
            NotificationVO vo = new NotificationVO();
            vo.setId(notification.getId());
            vo.setUserId(notification.getUserId());
            vo.setTitle(notification.getTitle());
            vo.setContent(notification.getContent());
            vo.setType(notification.getType());
            vo.setTypeName(getTypeName(notification.getType()));
            vo.setRelatedType(notification.getRelatedType());
            vo.setRelatedId(notification.getRelatedId());
            vo.setIsRead(notification.getIsRead());
            vo.setReadTime(notification.getReadTime());
            vo.setCreateTime(notification.getCreateTime());
            if (RELATED_TYPE_BOOK.equals(notification.getRelatedType()) && notification.getRelatedId() != null) {
                Book book = bookMap.get(notification.getRelatedId());
                if (book != null) {
                    vo.setBookTitle(book.getTitle());
                    vo.setBookCoverUrl(book.getCoverUrl());
                }
            }
            return vo;
        }).collect(Collectors.toList());
    }

    private List<BorrowRecord> findExpiringBorrowRecords(LocalDateTime now, LocalDateTime threeDaysLater) {
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getStatus, BorrowStatus.BORROWED.getCode())
                .isNotNull(BorrowRecord::getDueTime)
                .ge(BorrowRecord::getDueTime, now)
                .le(BorrowRecord::getDueTime, threeDaysLater);
        return borrowRecordMapper.selectList(queryWrapper);
    }

    private Map<Long, Book> queryBookMapForBorrowRecords(List<BorrowRecord> records) {
        List<Long> bookIds = records.stream()
                .map(BorrowRecord::getBookId)
                .distinct()
                .collect(Collectors.toList());
        return bookIds.isEmpty() ? Map.of() :
                bookMapper.selectBatchIds(bookIds).stream()
                        .collect(Collectors.toMap(Book::getId, book -> book));
    }

    private Set<Long> findExistingDueReminderRecordIds(List<BorrowRecord> records, LocalDateTime now) {
        List<Long> recordIds = records.stream()
                .map(BorrowRecord::getId)
                .collect(Collectors.toList());
        LambdaQueryWrapper<SysNotification> existQuery = new LambdaQueryWrapper<>();
        existQuery.in(SysNotification::getRelatedId, recordIds)
                .eq(SysNotification::getType, NotificationType.BORROW_DUE.getCode())
                .ge(SysNotification::getCreateTime, now.toLocalDate().atStartOfDay());
        List<SysNotification> existingNotifications = notificationMapper.selectList(existQuery);
        return existingNotifications.stream()
                .map(SysNotification::getRelatedId)
                .collect(Collectors.toSet());
    }

    private List<SysNotification> buildDueReminderNotifications(List<BorrowRecord> records, Map<Long, Book> bookMap,
                                                                Set<Long> existingRecordIds, LocalDateTime now) {
        List<SysNotification> notifications = new ArrayList<>();
        for (BorrowRecord record : records) {
            if (existingRecordIds.contains(record.getId())) {
                continue;
            }
            Book book = bookMap.get(record.getBookId());
            String bookTitle = book != null ? book.getTitle() : "未知图书";
            long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(now.toLocalDate(), record.getDueTime().toLocalDate());
            String content = String.format("您借阅的《%s》将于%d天后到期，请及时归还或续借。", bookTitle, daysRemaining);
            SysNotification notification = buildNotification(
                    record.getUserId(),
                    "借阅到期提醒",
                    content,
                    NotificationType.BORROW_DUE.getCode(),
                    RELATED_TYPE_BORROW_RECORD,
                    record.getId(),
                    now
            );
            notifications.add(notification);
        }
        return notifications;
    }

    private String getTypeName(String type) {
        if (type == null) {
            return "其他";
        }
        NotificationType notificationType = NotificationType.fromCode(type);
        if (notificationType != null) {
            return notificationType.getDescription();
        }
        return "其他";
    }
}
