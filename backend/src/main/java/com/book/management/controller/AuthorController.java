package com.book.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.management.common.Result;
import com.book.management.entity.Author;
import com.book.management.service.AuthorService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GetMapping("/list")
    public Result<List<Author>> list() {
        return Result.success(authorService.list());
    }

    @GetMapping("/page")
    public Result<Page<Author>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        return Result.success(authorService.page(current, size, name));
    }

    @GetMapping("/{id}")
    public Result<Author> getById(@PathVariable Long id) {
        return Result.success(authorService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody Author author) {
        authorService.save(author);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody Author author) {
        authorService.update(author);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        authorService.delete(id);
        return Result.success();
    }
}
