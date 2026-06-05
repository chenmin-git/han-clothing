package com.hanfu.service;

import com.hanfu.entity.Like;

public interface LikeService {
    boolean toggleLike(Long userId, Long targetId, String targetType);
    Long getLikeCount(Long targetId, String targetType);
    boolean checkUserLiked(Long userId, Long targetId, String targetType);
} 