package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.entity.SysPermission;
import com.book.management.entity.SysRolePermission;
import com.book.management.entity.SysUserRole;
import com.book.management.mapper.SysPermissionMapper;
import com.book.management.mapper.SysRolePermissionMapper;
import com.book.management.mapper.SysUserRoleMapper;
import com.book.management.service.SysPermissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SysPermissionServiceImpl implements SysPermissionService {

    private final SysPermissionMapper sysPermissionMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysUserRoleMapper sysUserRoleMapper;

    public SysPermissionServiceImpl(SysPermissionMapper sysPermissionMapper, SysRolePermissionMapper sysRolePermissionMapper, SysUserRoleMapper sysUserRoleMapper) {
        this.sysPermissionMapper = sysPermissionMapper;
        this.sysRolePermissionMapper = sysRolePermissionMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
    }

    @Override
    public List<SysPermission> list() {
        return sysPermissionMapper.selectList(new LambdaQueryWrapper<SysPermission>().orderByAsc(SysPermission::getSortOrder));
    }

    @Override
    public Page<SysPermission> page(Integer current, Integer size, String permissionName) {
        Page<SysPermission> page = new Page<>(current, size);
        LambdaQueryWrapper<SysPermission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(permissionName), SysPermission::getPermissionName, permissionName);
        queryWrapper.orderByAsc(SysPermission::getSortOrder);
        return sysPermissionMapper.selectPage(page, queryWrapper);
    }

    @Override
    public SysPermission getById(Long id) {
        return sysPermissionMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SysPermission permission) {
        sysPermissionMapper.insert(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysPermission permission) {
        sysPermissionMapper.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        sysRolePermissionMapper.delete(new LambdaQueryWrapper<SysRolePermission>().eq(SysRolePermission::getPermissionId, id));
        sysPermissionMapper.deleteById(id);
    }

    @Override
    public List<SysPermission> getPermissionsByUserId(Long userId) {
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (userRoles.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
        List<SysRolePermission> rolePermissions = sysRolePermissionMapper.selectList(
                new LambdaQueryWrapper<SysRolePermission>().in(SysRolePermission::getRoleId, roleIds));
        if (rolePermissions.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> permissionIds = rolePermissions.stream().map(SysRolePermission::getPermissionId).distinct().collect(Collectors.toList());
        return sysPermissionMapper.selectBatchIds(permissionIds);
    }
}
