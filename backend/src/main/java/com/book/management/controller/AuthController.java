package com.book.management.controller;

import com.book.management.common.Result;
import com.book.management.dto.LoginDTO;
import com.book.management.service.AuthService;
import com.book.management.vo.LoginVO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        try {
            return Result.success(authService.login(loginDTO));
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
