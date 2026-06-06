package com.book.management.common;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.entity.User;
import com.book.management.enums.UserRole;
import com.book.management.mapper.UserMapper;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtils {

    private SecurityUtils() {
    }

    public static String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public static User getCurrentUser(UserMapper userMapper) {
        String username = getCurrentUsername();
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    public static Long getCurrentUserId(UserMapper userMapper) {
        User user = getCurrentUser(userMapper);
        return user != null ? user.getId() : null;
    }

    public static boolean isCurrentUserAdmin(UserMapper userMapper) {
        User user = getCurrentUser(userMapper);
        return user != null && UserRole.ADMIN.getCode().equals(user.getRole());
    }
}
