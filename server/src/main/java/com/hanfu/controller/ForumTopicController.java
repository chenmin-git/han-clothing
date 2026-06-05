package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.ForumTopic;
import com.hanfu.service.ForumTopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 论坛主题控制器
 */
@RestController
@RequestMapping("/api/forum/topics")
@RequiredArgsConstructor
public class ForumTopicController {
    
    private final ForumTopicService topicService;
    
    @PostMapping
    public Result<ForumTopic> createTopic(@RequestBody ForumTopic topic) {
        try {
            return Result.success(topicService.createTopic(topic));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping
    public Result<ForumTopic> updateTopic(@RequestBody ForumTopic topic) {
        try {
            return Result.success(topicService.updateTopic(topic));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public Result<String> deleteTopic(@PathVariable Long id) {
        try {
            topicService.deleteTopic(id);
            return Result.success("删除成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public Result<ForumTopic> getTopicDetail(@PathVariable Long id) {
        try {
            return Result.success(topicService.getTopicDetail(id));
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/page")
    public Result<Page<ForumTopic>> getTopicPage(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(topicService.getTopicPage(page, pageSize, status));
    }
    
    @PutMapping("/{id}/status")
    public Result<String> updateTopicStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        try {
            topicService.updateTopicStatus(id, status);
            return Result.success("状态更新成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        }
    }
} 