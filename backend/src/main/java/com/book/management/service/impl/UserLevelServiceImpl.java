package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.UserLevel;
import com.book.management.mapper.UserLevelMapper;
import com.book.management.service.UserLevelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UserLevelServiceImpl implements UserLevelService {

    private final UserLevelMapper userLevelMapper;

    public UserLevelServiceImpl(UserLevelMapper userLevelMapper) {
        this.userLevelMapper = userLevelMapper;
    }

    @Override
    public List<UserLevel> list() {
        return userLevelMapper.selectList(
                new LambdaQueryWrapper<UserLevel>().orderByAsc(UserLevel::getSortOrder));
    }

    @Override
    public Page<UserLevel> page(Integer current, Integer size, String levelName) {
        Page<UserLevel> page = new Page<>(current, size);
        LambdaQueryWrapper<UserLevel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(levelName), UserLevel::getLevelName, levelName);
        queryWrapper.orderByAsc(UserLevel::getSortOrder);
        return userLevelMapper.selectPage(page, queryWrapper);
    }

    @Override
    public UserLevel getById(Long id) {
        return userLevelMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(UserLevel level) {
        userLevelMapper.insert(level);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserLevel level) {
        userLevelMapper.updateById(level);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        userLevelMapper.deleteById(id);
    }

    @Override
    public UserLevel getLevelByPoints(Integer points) {
        if (points == null) {
            points = 0;
        }
        LambdaQueryWrapper<UserLevel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.le(UserLevel::getMinPoints, points);
        queryWrapper.ge(UserLevel::getMaxPoints, points);
        queryWrapper.orderByDesc(UserLevel::getMinPoints);
        Page<UserLevel> page = new Page<>(1, 1);
        page.setSearchCount(false);
        userLevelMapper.selectPage(page, queryWrapper);
        return page.getRecords().stream().findFirst().orElse(null);
    }

    @Override
    public UserLevel getNextLevel(Integer points) {
        if (points == null) {
            points = 0;
        }
        LambdaQueryWrapper<UserLevel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.gt(UserLevel::getMinPoints, points);
        queryWrapper.orderByAsc(UserLevel::getMinPoints);
        Page<UserLevel> page = new Page<>(1, 1);
        page.setSearchCount(false);
        userLevelMapper.selectPage(page, queryWrapper);
        return page.getRecords().stream().findFirst().orElse(null);
    }
}
