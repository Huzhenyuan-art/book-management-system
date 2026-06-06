package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.common.SecurityUtils;
import com.book.management.mapper.UserMapper;
import com.book.management.service.NotificationService;
import com.book.management.vo.NotificationVO;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserMapper userMapper;

    public NotificationController(NotificationService notificationService, UserMapper userMapper) {
        this.notificationService = notificationService;
        this.userMapper = userMapper;
    }

    @GetMapping("/page")
    public Result<Page<NotificationVO>> getPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(required = false) String type) {
        Long userId = SecurityUtils.getCurrentUserId(userMapper);
        Page<NotificationVO> page = notificationService.getNotificationPage(
                userId, current, size, isRead, type);
        return Result.success(page);
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> getUnreadCount() {
        Long userId = SecurityUtils.getCurrentUserId(userMapper);
        long unreadCount = notificationService.getUnreadCount(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("unreadCount", unreadCount);
        return Result.success(result);
    }

    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId(userMapper);
        boolean success = notificationService.markAsRead(userId, id);
        if (success) {
            return Result.success();
        } else {
            return Result.error("标记已读失败");
        }
    }

    @PostMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = SecurityUtils.getCurrentUserId(userMapper);
        notificationService.markAllAsRead(userId);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId(userMapper);
        boolean success = notificationService.deleteNotification(userId, id);
        if (success) {
            return Result.success();
        } else {
            return Result.error("删除失败");
        }
    }
}
