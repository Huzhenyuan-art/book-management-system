package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.PointsChangeDTO;
import com.book.management.entity.UserPointsLog;
import com.book.management.vo.UserPointsVO;

public interface UserPointsService {
    UserPointsVO getUserPointsInfo(Long userId);

    void addPoints(PointsChangeDTO dto);

    void subtractPoints(PointsChangeDTO dto);

    void changePoints(PointsChangeDTO dto);

    Page<UserPointsLog> getUserPointsLog(Long userId, Integer current, Integer size, String type);

    void recalculateUserLevel(Long userId);
}
