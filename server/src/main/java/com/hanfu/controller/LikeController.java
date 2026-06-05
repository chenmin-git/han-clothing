package com.hanfu.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.hanfu.common.Result;
import com.hanfu.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    @Autowired
    private LikeService likeService;

    private static final List<String> VALID_TARGET_TYPES = Arrays.asList(
        "celebrity", "history", "craft", "comment", "topic"
    );

    @PostMapping("/{targetType}/{targetId}")
    public Result<Map<String, Object>> toggleLike(
            @PathVariable String targetType,
            @PathVariable Long targetId) {
        if (!VALID_TARGET_TYPES.contains(targetType)) {
            return Result.error("无效的目标类型");
        }
        boolean liked = likeService.toggleLike(StpUtil.getLoginIdAsLong(), targetId, targetType);
        Long likeCount = likeService.getLikeCount(targetId, targetType);
        
        Map<String, Object> result = new HashMap<>();
        result.put("isLiked", liked);
        result.put("count", likeCount);
        return Result.success(result);
    }

    @GetMapping("/{targetType}/{targetId}")
    public Result<Map<String, Object>> getLikeStatus(
            @PathVariable String targetType,
            @PathVariable Long targetId) {
        if (!VALID_TARGET_TYPES.contains(targetType)) {
            return Result.error("无效的目标类型");
        }
        boolean liked = likeService.checkUserLiked(StpUtil.getLoginIdAsLong(), targetId, targetType);
        Long likeCount = likeService.getLikeCount(targetId, targetType);
        
        Map<String, Object> result = new HashMap<>();
        result.put("isLiked", liked);
        result.put("count", likeCount);
        return Result.success(result);
    }
}