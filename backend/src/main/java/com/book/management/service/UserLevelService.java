package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.UserLevel;

import java.util.List;

public interface UserLevelService {
    List<UserLevel> list();

    Page<UserLevel> page(Integer current, Integer size, String levelName);

    UserLevel getById(Long id);

    void save(UserLevel level);

    void update(UserLevel level);

    void delete(Long id);

    UserLevel getLevelByPoints(Integer points);

    UserLevel getNextLevel(Integer points);
}
