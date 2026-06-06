package com.book.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.management.config.FileUploadConfig;
import com.book.management.dto.UpdateProfileDTO;
import com.book.management.entity.User;
import com.book.management.mapper.UserMapper;
import com.book.management.service.ProfileService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final UserMapper userMapper;

    public ProfileServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User getProfile() {
        String username = getCurrentUsername();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UpdateProfileDTO dto) {
        String username = getCurrentUsername();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String uploadAvatar(MultipartFile file) throws IOException {
        validateFile(file);

        String newFilename = generateNewFilename(file);
        saveFile(file, newFilename);

        String avatarUrl = updateUserAvatar(newFilename);
        return avatarUrl;
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new IllegalArgumentException("文件名不能为空");
        }
    }

    private String generateNewFilename(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        return UUID.randomUUID().toString() + extension;
    }

    private void saveFile(MultipartFile file, String newFilename) throws IOException {
        File uploadDir = new File(FileUploadConfig.UPLOAD_PATH);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        File destFile = new File(FileUploadConfig.UPLOAD_PATH + newFilename);
        file.transferTo(destFile);
    }

    private String updateUserAvatar(String newFilename) {
        String username = getCurrentUsername();
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username));
        if (user != null) {
            String avatarUrl = FileUploadConfig.ACCESS_PATH + newFilename;
            user.setAvatar(avatarUrl);
            userMapper.updateById(user);
            return avatarUrl;
        }
        throw new IllegalArgumentException("用户不存在");
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
}
