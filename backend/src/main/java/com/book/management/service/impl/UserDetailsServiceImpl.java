package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.entity.SysPermission;
import com.book.management.entity.SysRole;
import com.book.management.entity.SysRolePermission;
import com.book.management.entity.SysUserRole;
import com.book.management.entity.User;
import com.book.management.enums.RoleStatus;
import com.book.management.enums.UserStatus;
import com.book.management.mapper.SysPermissionMapper;
import com.book.management.mapper.SysRoleMapper;
import com.book.management.mapper.SysRolePermissionMapper;
import com.book.management.mapper.SysUserRoleMapper;
import com.book.management.mapper.UserMapper;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserMapper userMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysPermissionMapper sysPermissionMapper;

    public UserDetailsServiceImpl(UserMapper userMapper,
                                  SysUserRoleMapper sysUserRoleMapper,
                                  SysRoleMapper sysRoleMapper,
                                  SysRolePermissionMapper sysRolePermissionMapper,
                                  SysPermissionMapper sysPermissionMapper) {
        this.userMapper = userMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysRolePermissionMapper = sysRolePermissionMapper;
        this.sysPermissionMapper = sysPermissionMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        if (UserStatus.DISABLED.getCode().equals(user.getStatus())) {
            throw new org.springframework.security.authentication.DisabledException("用户已被禁用");
        }

        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole()));

        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        if (!userRoles.isEmpty()) {
            List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
            List<SysRole> roles = sysRoleMapper.selectBatchIds(roleIds);
            for (SysRole role : roles) {
                if (RoleStatus.ENABLED.getCode().equals(role.getStatus())) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getRoleCode()));
                }
            }
            List<SysRolePermission> rolePermissions = sysRolePermissionMapper.selectList(
                    new LambdaQueryWrapper<SysRolePermission>().in(SysRolePermission::getRoleId, roleIds));
            if (!rolePermissions.isEmpty()) {
                List<Long> permissionIds = rolePermissions.stream()
                        .map(SysRolePermission::getPermissionId).distinct().collect(Collectors.toList());
                List<SysPermission> permissions = sysPermissionMapper.selectBatchIds(permissionIds);
                for (SysPermission permission : permissions) {
                    authorities.add(new SimpleGrantedAuthority(permission.getPermissionCode()));
                }
            }
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }
}
