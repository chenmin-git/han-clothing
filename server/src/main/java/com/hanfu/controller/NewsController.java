package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.News;
import com.hanfu.service.NewsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping
    public Result<Page<News>> getNewsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category) {
        return Result.success(newsService.getNewsList(page, size, category));
    }

    @GetMapping("/{id}")
    public Result<News> getNewsDetail(@PathVariable Long id) {
        return Result.success(newsService.getNewsDetail(id));
    }

    @GetMapping("/admin/list")
    public Result<Page<News>> getNewsListAdmin(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        return Result.success(newsService.getNewsListAdmin(page, size, title, category, status));
    }

    @PostMapping("/admin")
    public Result<Void> createNews(@RequestBody News news) {
        newsService.createNews(news);
        return Result.success();
    }

    @PutMapping("/admin/{id}")
    public Result<Void> updateNews(@PathVariable Long id, @RequestBody News news) {
        news.setId(id);
        newsService.updateNews(news);
        return Result.success();
    }

    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteNews(@PathVariable Long id) {
        newsService.deleteNews(id);
        return Result.success();
    }

    @PutMapping("/admin/{id}/status")
    public Result<Void> updateNewsStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        newsService.updateNewsStatus(id, status);
        return Result.success();
    }
} 