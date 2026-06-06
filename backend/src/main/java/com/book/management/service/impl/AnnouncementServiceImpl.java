package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.AnnouncementDTO;
import com.book.management.entity.SysAnnouncement;
import com.book.management.entity.User;
import com.book.management.enums.AnnouncementStatus;
import com.book.management.enums.NotificationType;
import com.book.management.enums.UserStatus;
import com.book.management.mapper.SysAnnouncementMapper;
import com.book.management.mapper.UserMapper;
import com.book.management.service.AnnouncementService;
import com.book.management.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    private final SysAnnouncementMapper announcementMapper;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    public AnnouncementServiceImpl(SysAnnouncementMapper announcementMapper,
                                   UserMapper userMapper,
                                   NotificationService notificationService) {
        this.announcementMapper = announcementMapper;
        this.userMapper = userMapper;
        this.notificationService = notificationService;
    }

    @Override
    public Page<SysAnnouncement> getAnnouncementPage(Integer current, Integer size, String type, Integer status) {
        Page<SysAnnouncement> page = new Page<>(current, size);
        LambdaQueryWrapper<SysAnnouncement> queryWrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.isEmpty()) {
            queryWrapper.eq(SysAnnouncement::getType, type);
        }
        if (status != null) {
            queryWrapper.eq(SysAnnouncement::getStatus, status);
        }
        queryWrapper.orderByDesc(SysAnnouncement::getPriority)
                .orderByDesc(SysAnnouncement::getPublishTime)
                .orderByDesc(SysAnnouncement::getCreateTime);
        return announcementMapper.selectPage(page, queryWrapper);
    }

    @Override
    public List<SysAnnouncement> getActiveAnnouncements() {
        LambdaQueryWrapper<SysAnnouncement> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysAnnouncement::getStatus, AnnouncementStatus.PUBLISHED.getCode())
                .and(wrapper -> wrapper.isNull(SysAnnouncement::getExpireTime)
                        .or()
                        .gt(SysAnnouncement::getExpireTime, LocalDateTime.now()))
                .orderByDesc(SysAnnouncement::getPriority)
                .orderByDesc(SysAnnouncement::getPublishTime);
        return announcementMapper.selectList(queryWrapper);
    }

    @Override
    public SysAnnouncement getAnnouncementDetail(Long id) {
        return announcementMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysAnnouncement createAnnouncement(AnnouncementDTO dto, Long publisherId, String publisherName) {
        SysAnnouncement announcement = new SysAnnouncement();
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setType(dto.getType() != null ? dto.getType() : "NORMAL");
        announcement.setPriority(dto.getPriority() != null ? dto.getPriority() : 0);
        announcement.setStatus(dto.getStatus() != null ? dto.getStatus() : AnnouncementStatus.DRAFT.getCode());
        announcement.setExpireTime(dto.getExpireTime());
        announcement.setPublisherId(publisherId);
        announcement.setPublisherName(publisherName);
        if (AnnouncementStatus.PUBLISHED.getCode().equals(dto.getStatus())) {
            announcement.setPublishTime(LocalDateTime.now());
        }
        announcement.setCreateTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.insert(announcement);

        if (AnnouncementStatus.PUBLISHED.getCode().equals(dto.getStatus())) {
            sendNotificationToAllUsers(announcement);
        }
        return announcement;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysAnnouncement updateAnnouncement(AnnouncementDTO dto) {
        SysAnnouncement announcement = announcementMapper.selectById(dto.getId());
        if (announcement == null) {
            throw new RuntimeException("公告不存在");
        }
        Integer oldStatus = announcement.getStatus();
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setType(dto.getType() != null ? dto.getType() : announcement.getType());
        announcement.setPriority(dto.getPriority() != null ? dto.getPriority() : announcement.getPriority());
        announcement.setExpireTime(dto.getExpireTime());
        announcement.setUpdateTime(LocalDateTime.now());

        if (dto.getStatus() != null && !dto.getStatus().equals(oldStatus)) {
            announcement.setStatus(dto.getStatus());
            if (AnnouncementStatus.PUBLISHED.getCode().equals(dto.getStatus())
                    && !AnnouncementStatus.PUBLISHED.getCode().equals(oldStatus)) {
                announcement.setPublishTime(LocalDateTime.now());
                sendNotificationToAllUsers(announcement);
            }
        }
        announcementMapper.updateById(announcement);
        return announcement;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAnnouncement(Long id) {
        return announcementMapper.deleteById(id) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publishAnnouncement(Long id, Long publisherId, String publisherName) {
        SysAnnouncement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            return false;
        }
        if (AnnouncementStatus.PUBLISHED.getCode().equals(announcement.getStatus())) {
            return true;
        }
        announcement.setStatus(AnnouncementStatus.PUBLISHED.getCode());
        announcement.setPublisherId(publisherId);
        announcement.setPublisherName(publisherName);
        announcement.setPublishTime(LocalDateTime.now());
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);
        sendNotificationToAllUsers(announcement);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean withdrawAnnouncement(Long id) {
        SysAnnouncement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            return false;
        }
        announcement.setStatus(AnnouncementStatus.WITHDRAWN.getCode());
        announcement.setUpdateTime(LocalDateTime.now());
        announcementMapper.updateById(announcement);
        return true;
    }

    private void sendNotificationToAllUsers(SysAnnouncement announcement) {
        List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getStatus, UserStatus.ENABLED.getCode()));
        if (users.isEmpty()) {
            return;
        }
        List<Long> userIds = users.stream()
                .map(User::getId)
                .collect(Collectors.toList());
        notificationService.sendBatchNotification(
                userIds,
                "【系统公告】" + announcement.getTitle(),
                announcement.getContent(),
                NotificationType.ANNOUNCEMENT.getCode(),
                NotificationType.ANNOUNCEMENT.getCode(),
                announcement.getId()
        );
    }
}
