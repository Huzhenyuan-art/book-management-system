package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.book.management.entity.SysNotification;
import com.book.management.vo.NotificationVO;

import java.util.List;

public interface NotificationService extends IService<SysNotification> {

    void sendNotification(Long userId, String title, String content, String type, String relatedType, Long relatedId);

    void sendBatchNotification(List<Long> userIds, String title, String content, String type, String relatedType, Long relatedId);

    Page<NotificationVO> getNotificationPage(Long userId, Integer current, Integer size, Integer isRead, String type);

    long getUnreadCount(Long userId);

    boolean markAsRead(Long userId, Long notificationId);

    boolean markAllAsRead(Long userId);

    boolean deleteNotification(Long userId, Long notificationId);

    void sendBorrowDueReminders();

    void sendReservationSuccess(Long userId, Long bookId, Long reservationId);

    void sendBorrowSuccess(Long userId, Long bookId, Long borrowRecordId);
}
