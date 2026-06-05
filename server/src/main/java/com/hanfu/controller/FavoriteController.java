package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {
    
    private final FavoriteService favoriteService;
    
    @PostMapping("/{type}/{id}")
    public Result<String> favorite(@PathVariable String type, @PathVariable Long id) {
        try {
            favoriteService.favorite(id, type);
            return Result.success("收藏成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{type}/{id}")
    public Result<String> unfavorite(@PathVariable String type, @PathVariable Long id) {
        favoriteService.unfavorite(id, type);
        return Result.success("取消收藏成功");
    }
    
    @GetMapping("/{type}/{id}")
    public Result<Map<String, Object>> getFavoriteStatus(@PathVariable String type, @PathVariable Long id) {
        return Result.success(favoriteService.getFavoriteStatus(id, type));
    }
    
    @GetMapping("/{type}")
    public Result<Page<?>> getFavorites(
            @PathVariable String type,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        // 根据类型确定目标类
        Class<?> targetClass = getTargetClass(type);
        return Result.success(favoriteService.getFavoriteList(type, page, pageSize, targetClass));
    }
    
    private Class<?> getTargetClass(String type) {
        System.out.println("Received type: " + type);
        return switch (type) {
            case "activity" -> com.hanfu.entity.HanfuActivity.class;
            case "product" -> com.hanfu.entity.HanfuProduct.class;
            case "craft" -> com.hanfu.entity.HanfuCraft.class;
            case "history" -> com.hanfu.entity.HanfuHistory.class;
            case "celebrity" -> com.hanfu.entity.HanfuCelebrity.class;
            case "topic" -> com.hanfu.entity.ForumTopic.class;
            default -> {
                System.out.println("Unsupported type: " + type);
                throw new IllegalArgumentException("不支持的目标类型: " + type);
            }
        };
    }
} 