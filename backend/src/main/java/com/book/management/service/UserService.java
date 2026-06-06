package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.SysRole;
import com.book.management.entity.User;

import java.util.List;

public interface UserService {
    Page<User> getPage(Integer current, Integer size, String username);

    void save(User user);

    void update(User user);

    void delete(Long id);

    void assignRoles(Long userId, List<Long> roleIds);

    List<Long> getRoleIds(Long userId);

    List<SysRole> getRoles(Long userId);
}
