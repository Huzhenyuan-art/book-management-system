package com.book.management.service;

import com.book.management.dto.UpdateProfileDTO;
import com.book.management.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProfileService {
    User getProfile();

    void updateProfile(UpdateProfileDTO dto);

    String uploadAvatar(MultipartFile file) throws IOException;
}
