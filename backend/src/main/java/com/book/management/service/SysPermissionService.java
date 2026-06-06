package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.SysPermission;

import java.util.List;

public interface SysPermissionService {
    List<SysPermission> list();
    Page<SysPermission> page(Integer current, Integer size, String permissionName);
    SysPermission getById(Long id);
    void save(SysPermission permission);
    void update(SysPermission permission);
    void delete(Long id);
    List<SysPermission> getPermissionsByUserId(Long userId);
}
