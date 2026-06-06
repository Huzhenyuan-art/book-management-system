package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.dto.PointsChangeDTO;
import com.book.management.entity.UserPointsLog;
import com.book.management.service.UserPointsService;
import com.book.management.vo.UserPointsVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-points")
public class UserPointsController {

    private final UserPointsService userPointsService;

    public UserPointsController(UserPointsService userPointsService) {
        this.userPointsService = userPointsService;
    }

    @GetMapping("/{userId}/info")
    public Result<UserPointsVO> getUserPointsInfo(@PathVariable Long userId) {
        return Result.success(userPointsService.getUserPointsInfo(userId));
    }

    @GetMapping("/{userId}/log")
    public Result<Page<UserPointsLog>> getUserPointsLog(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type) {
        return Result.success(userPointsService.getUserPointsLog(userId, current, size, type));
    }

    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> addPoints(@Validated @RequestBody PointsChangeDTO dto) {
        userPointsService.addPoints(dto);
        return Result.success();
    }

    @PostMapping("/subtract")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> subtractPoints(@Validated @RequestBody PointsChangeDTO dto) {
        userPointsService.subtractPoints(dto);
        return Result.success();
    }

    @PostMapping("/change")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> changePoints(@Validated @RequestBody PointsChangeDTO dto) {
        userPointsService.changePoints(dto);
        return Result.success();
    }

    @PostMapping("/{userId}/recalculate-level")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> recalculateUserLevel(@PathVariable Long userId) {
        userPointsService.recalculateUserLevel(userId);
        return Result.success();
    }
}
