package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.common.SecurityUtils;
import com.book.management.dto.AnnouncementDTO;
import com.book.management.entity.SysAnnouncement;
import com.book.management.entity.User;
import com.book.management.enums.UserRole;
import com.book.management.mapper.UserMapper;
import com.book.management.service.AnnouncementService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;
    private final UserMapper userMapper;

    public AnnouncementController(AnnouncementService announcementService, UserMapper userMapper) {
        this.announcementService = announcementService;
        this.userMapper = userMapper;
    }

    private void checkAdminPermission() {
        if (!SecurityUtils.isCurrentUserAdmin(userMapper)) {
            throw new RuntimeException("只有管理员可以操作");
        }
    }

    @GetMapping("/page")
    public Result<Page<SysAnnouncement>> getPage(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        Page<SysAnnouncement> page = announcementService.getAnnouncementPage(
                current, size, type, status);
        return Result.success(page);
    }

    @GetMapping("/active")
    public Result<List<SysAnnouncement>> getActiveAnnouncements() {
        List<SysAnnouncement> list = announcementService.getActiveAnnouncements();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result<SysAnnouncement> getDetail(@PathVariable Long id) {
        SysAnnouncement announcement = announcementService.getAnnouncementDetail(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }
        return Result.success(announcement);
    }

    @PostMapping
    public Result<SysAnnouncement> create(@Valid @RequestBody AnnouncementDTO dto) {
        try {
            checkAdminPermission();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
        User user = SecurityUtils.getCurrentUser(userMapper);
        Long publisherId = user.getId();
        String publisherName = user.getNickname() != null ? user.getNickname() : user.getUsername();
        SysAnnouncement announcement = announcementService.createAnnouncement(
                dto, publisherId, publisherName);
        return Result.success(announcement);
    }

    @PutMapping
    public Result<SysAnnouncement> update(@Valid @RequestBody AnnouncementDTO dto) {
        try {
            checkAdminPermission();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
        try {
            SysAnnouncement announcement = announcementService.updateAnnouncement(dto);
            return Result.success(announcement);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        try {
            checkAdminPermission();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
        boolean success = announcementService.deleteAnnouncement(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error("删除失败");
        }
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        try {
            checkAdminPermission();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
        User user = SecurityUtils.getCurrentUser(userMapper);
        Long publisherId = user.getId();
        String publisherName = user.getNickname() != null ? user.getNickname() : user.getUsername();
        boolean success = announcementService.publishAnnouncement(
                id, publisherId, publisherName);
        if (success) {
            return Result.success();
        } else {
            return Result.error("发布失败");
        }
    }

    @PostMapping("/{id}/withdraw")
    public Result<Void> withdraw(@PathVariable Long id) {
        try {
            checkAdminPermission();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
        boolean success = announcementService.withdrawAnnouncement(id);
        if (success) {
            return Result.success();
        } else {
            return Result.error("下架失败");
        }
    }
}
