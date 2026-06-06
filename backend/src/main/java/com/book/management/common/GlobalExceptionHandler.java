package com.book.management.common;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(org.springframework.security.authentication.InternalAuthenticationServiceException.class)
    public Result<Void> handleInternalAuthenticationServiceException(org.springframework.security.authentication.InternalAuthenticationServiceException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(org.springframework.security.authentication.DisabledException.class)
    public Result<Void> handleDisabledException(org.springframework.security.authentication.DisabledException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public Result<Void> handleBadCredentialsException(org.springframework.security.authentication.BadCredentialsException e) {
        return Result.error("用户名或密码错误");
    }

    @ExceptionHandler(java.sql.SQLIntegrityConstraintViolationException.class)
    public Result<Void> handleSQLIntegrityConstraintViolationException(java.sql.SQLIntegrityConstraintViolationException e) {
        String message = e.getMessage();
        if ((message.contains("Duplicate entry") && message.contains("uk_isbn"))
                || (message.contains("Unique index or primary key violation") && message.contains("uk_isbn"))) {
            return Result.error("ISBN号已存在");
        }
        return Result.error("数据库约束冲突: " + message);
    }

    @ExceptionHandler(org.springframework.dao.DuplicateKeyException.class)
    public Result<Void> handleDuplicateKeyException(org.springframework.dao.DuplicateKeyException e) {
        String message = e.getMessage();
        if (message.contains("uk_isbn")) {
            return Result.error("ISBN号已存在");
        }
        return Result.error("数据库唯一约束冲突: " + message);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        e.printStackTrace();
        return Result.error("服务器内部错误: " + e.getMessage());
    }

    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public Result<Void> handleMethodArgumentNotValidException(org.springframework.web.bind.MethodArgumentNotValidException e) {
        return Result.error(e.getBindingResult().getAllErrors().get(0).getDefaultMessage());
    }
}
