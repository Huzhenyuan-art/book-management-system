package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.AnnouncementDTO;
import com.book.management.entity.SysAnnouncement;

import java.util.List;

public interface AnnouncementService {

    Page<SysAnnouncement> getAnnouncementPage(Integer current, Integer size, String type, Integer status);

    List<SysAnnouncement> getActiveAnnouncements();

    SysAnnouncement getAnnouncementDetail(Long id);

    SysAnnouncement createAnnouncement(AnnouncementDTO dto, Long publisherId, String publisherName);

    SysAnnouncement updateAnnouncement(AnnouncementDTO dto);

    boolean deleteAnnouncement(Long id);

    boolean publishAnnouncement(Long id, Long publisherId, String publisherName);

    boolean withdrawAnnouncement(Long id);
}
