package com.hanfu.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.Comment;
import com.hanfu.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 通用评论控制器
 * 支持对任何类型内容（历史、工艺、名人等）的评论操作
 */
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    
    private final CommentService commentService;
    
    /**
     * 获取评论列表
     */
    @GetMapping
    public Result<Page<Comment>> getComments(
            @RequestParam Long targetId,
            @RequestParam String targetType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "newest") String sortBy) {
        try {
            return Result.success(commentService.getComments(targetId, targetType, page, pageSize, sortBy));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 创建评论
     */
    @PostMapping
    public Result<Comment> addComment(
            @RequestParam Long targetId,
            @RequestParam String targetType,
            @RequestParam String content) {
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            return Result.success(commentService.addComment(targetId, targetType, content, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 创建回复
     */
    @PostMapping("/{commentId}/replies")
    public Result<Comment> addReply(
            @PathVariable Long commentId,
            @RequestParam String content,
            @RequestParam(required = false) Long replyTo) {
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            return Result.success(commentService.addReply(commentId, content, userId, replyTo));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取评论的回复列表
     */
    @GetMapping("/{commentId}/replies")
    public Result<Page<Comment>> getReplies(
            @PathVariable Long commentId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            return Result.success(commentService.getReplies(commentId, page, pageSize));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/{commentId}")
    public Result<Void> deleteComment(@PathVariable Long commentId) {
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            boolean success = commentService.deleteComment(commentId, userId);
            return success ? Result.success() : Result.error("删除失败");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 点赞/取消点赞评论
     */
    @PostMapping("/{commentId}/like")
    public Result<Comment> toggleLike(@PathVariable Long commentId) {
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            return Result.success(commentService.toggleLike(commentId, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取评论数量
     */
    @GetMapping("/count")
    public Result<Integer> countComments(
            @RequestParam Long targetId,
            @RequestParam String targetType) {
        try {
            return Result.success(commentService.countComments(targetId, targetType));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
} 