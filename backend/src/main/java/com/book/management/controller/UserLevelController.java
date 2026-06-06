package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.entity.UserLevel;
import com.book.management.service.UserLevelService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user-levels")
public class UserLevelController {

    private final UserLevelService userLevelService;

    public UserLevelController(UserLevelService userLevelService) {
        this.userLevelService = userLevelService;
    }

    @GetMapping("/list")
    public Result<List<UserLevel>> list() {
        return Result.success(userLevelService.list());
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<UserLevel>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String levelName) {
        return Result.success(userLevelService.page(current, size, levelName));
    }

    @GetMapping("/{id}")
    public Result<UserLevel> getById(@PathVariable Long id) {
        return Result.success(userLevelService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> save(@RequestBody UserLevel level) {
        userLevelService.save(level);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> update(@RequestBody UserLevel level) {
        userLevelService.update(level);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        userLevelService.delete(id);
        return Result.success();
    }
}
