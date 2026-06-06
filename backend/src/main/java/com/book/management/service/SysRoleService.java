package com.book.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.SysRole;

import java.util.List;

public interface SysRoleService {
    List<SysRole> list();
    Page<SysRole> page(Integer current, Integer size, String roleName);
    SysRole getById(Long id);
    void save(SysRole role);
    void update(SysRole role);
    void delete(Long id);
    void assignPermissions(Long roleId, List<Long> permissionIds);
    List<Long> getPermissionIds(Long roleId);
}
