package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.dto.PointsChangeDTO;
import com.book.management.entity.User;
import com.book.management.entity.UserLevel;
import com.book.management.entity.UserPointsLog;
import com.book.management.mapper.UserMapper;
import com.book.management.mapper.UserPointsLogMapper;
import com.book.management.service.UserLevelService;
import com.book.management.service.UserPointsService;
import com.book.management.vo.UserPointsVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserPointsServiceImpl implements UserPointsService {

    private final UserMapper userMapper;
    private final UserPointsLogMapper userPointsLogMapper;
    private final UserLevelService userLevelService;

    public UserPointsServiceImpl(UserMapper userMapper, UserPointsLogMapper userPointsLogMapper, UserLevelService userLevelService) {
        this.userMapper = userMapper;
        this.userPointsLogMapper = userPointsLogMapper;
        this.userLevelService = userLevelService;
    }

    @Override
    public UserPointsVO getUserPointsInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        UserPointsVO vo = new UserPointsVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setCurrentPoints(user.getPoints() != null ? user.getPoints() : 0);
        UserLevel currentLevel = userLevelService.getLevelByPoints(user.getPoints());
        if (currentLevel != null) {
            vo.setLevelId(currentLevel.getId());
            vo.setLevelName(currentLevel.getLevelName());
            vo.setLevelCode(currentLevel.getLevelCode());
            vo.setLevelDescription(currentLevel.getDescription());
        }

        UserLevel nextLevel = userLevelService.getNextLevel(user.getPoints());
        if (nextLevel != null) {
            vo.setNextLevelPoints(nextLevel.getMinPoints());
            vo.setPointsToNextLevel(nextLevel.getMinPoints() - vo.getCurrentPoints());
            vo.setNextLevelName(nextLevel.getLevelName());
        } else {
            vo.setNextLevelName("已达最高等级");
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPoints(PointsChangeDTO dto) {
        if (dto.getPoints() < 0) {
            throw new RuntimeException("增加积分不能为负数");
        }
        changePoints(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void subtractPoints(PointsChangeDTO dto) {
        if (dto.getPoints() < 0) {
            throw new RuntimeException("扣除积分不能为负数");
        }
        dto.setPoints(-dto.getPoints());
        changePoints(dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePoints(PointsChangeDTO dto) {
        User user = userMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
        int newPoints = currentPoints + dto.getPoints();

        if (newPoints < 0) {
            throw new RuntimeException("用户积分不足，当前积分: " + currentPoints);
        }

        user.setPoints(newPoints);

        UserLevel newLevel = userLevelService.getLevelByPoints(newPoints);
        if (newLevel != null) {
            user.setLevelId(newLevel.getId());
        }

        userMapper.updateById(user);

        UserPointsLog log = new UserPointsLog();
        log.setUserId(dto.getUserId());
        log.setPoints(dto.getPoints());
        log.setType(dto.getType());
        log.setSource(dto.getSource());
        log.setRelatedId(dto.getRelatedId());
        log.setBalance(newPoints);
        log.setOperator(dto.getOperator());
        userPointsLogMapper.insert(log);
    }

    @Override
    public Page<UserPointsLog> getUserPointsLog(Long userId, Integer current, Integer size, String type) {
        Page<UserPointsLog> page = new Page<>(current, size);
        LambdaQueryWrapper<UserPointsLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserPointsLog::getUserId, userId);
        queryWrapper.eq(StringUtils.hasText(type), UserPointsLog::getType, type);
        queryWrapper.orderByDesc(UserPointsLog::getCreateTime);
        return userPointsLogMapper.selectPage(page, queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recalculateUserLevel(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        UserLevel level = userLevelService.getLevelByPoints(user.getPoints());
        if (level != null) {
            user.setLevelId(level.getId());
            userMapper.updateById(user);
        }
    }
}
