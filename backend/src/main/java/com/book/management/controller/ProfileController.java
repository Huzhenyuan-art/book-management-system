package com.book.management.controller;

import com.book.management.common.Result;
import com.book.management.dto.UpdateProfileDTO;
import com.book.management.entity.User;
import com.book.management.service.ProfileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public Result<User> getProfile() {
        try {
            return Result.success(profileService.getProfile());
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<Void> updateProfile(@RequestBody UpdateProfileDTO dto) {
        try {
            profileService.updateProfile(dto);
            return Result.success();
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        try {
            return Result.success(profileService.uploadAvatar(file));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
