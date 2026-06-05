package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.HanfuActivity;
import com.hanfu.service.FavoriteService;
import com.hanfu.service.HanfuActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/activity")
@RequiredArgsConstructor
public class HanfuActivityController {
    
    private final HanfuActivityService activityService;
    private final FavoriteService favoriteService;
    
    @GetMapping("/page")
    public Result<Page<HanfuActivity>> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "status", required = false) Integer status) {
        return Result.success(activityService.getPage(page, pageSize, title, status));
    }
    
    @GetMapping("/{id}")
    public Result<HanfuActivity> getById(@PathVariable Long id) {
        return Result.success(activityService.getById(id));
    }
    
    @PostMapping
    public Result<String> save(@RequestBody HanfuActivity activity) {
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        activity.setCurrentParticipants(0);
        activityService.save(activity);
        return Result.success("新增成功");
    }
    
    @PutMapping
    public Result<String> update(@RequestBody HanfuActivity activity) {
        activity.setUpdateTime(LocalDateTime.now());
        activityService.updateById(activity);
        return Result.success("修改成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        activityService.removeById(id);
        return Result.success("删除成功");
    }
    
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        activityService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }
    
    @PostMapping("/{id}/join")
    public Result<String> joinActivity(@PathVariable Long id) {
        try {
            activityService.joinActivity(id);
            return Result.success("报名成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PostMapping("/{id}/favorite")
    public Result<String> favorite(@PathVariable Long id) {
        try {
            favoriteService.favorite(id, "activity");
            return Result.success("收藏成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}/favorite")
    public Result<String> unfavorite(@PathVariable Long id) {
        favoriteService.unfavorite(id, "activity");
        return Result.success("取消收藏成功");
    }

    
    @GetMapping("/favorites")
    public Result<Page<HanfuActivity>> getFavorites(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return Result.success(favoriteService.getFavoriteList("activity", page, pageSize, HanfuActivity.class));
    }
} 