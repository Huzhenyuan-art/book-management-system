package com.book.management.task;

import com.book.management.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NotificationTask {

    private static final Logger logger = LoggerFactory.getLogger(NotificationTask.class);

    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 9 * * ?")
    public void sendBorrowDueReminders() {
        logger.info("开始执行借阅到期提醒任务");
        try {
            notificationService.sendBorrowDueReminders();
            logger.info("借阅到期提醒任务执行完成");
        } catch (Exception e) {
            logger.error("借阅到期提醒任务执行失败", e);
        }
    }
}
