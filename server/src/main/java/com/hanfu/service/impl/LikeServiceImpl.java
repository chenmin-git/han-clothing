package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.hanfu.entity.Like;
import com.hanfu.mapper.LikeMapper;
import com.hanfu.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LikeServiceImpl implements LikeService {

    @Autowired
    private LikeMapper likeMapper;

    @Override
    @Transactional
    public boolean toggleLike(Long userId, Long targetId, String targetType) {
        QueryWrapper<Like> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                   .eq("target_id", targetId)
                   .eq("target_type", targetType);
        
        Like existingLike = likeMapper.selectOne(queryWrapper);
        
        if (existingLike != null) {
            // Unlike
            return likeMapper.delete(queryWrapper) > 0;
        } else {
            // Like
            Like newLike = new Like();
            newLike.setUserId(userId);
            newLike.setTargetId(targetId);
            newLike.setTargetType(targetType);
            newLike.setCreateTime(LocalDateTime.now());
            newLike.setUpdateTime(LocalDateTime.now());
            return likeMapper.insert(newLike) > 0;
        }
    }

    @Override
    public Long getLikeCount(Long targetId, String targetType) {
        return likeMapper.getLikeCount(targetId, targetType);
    }

    @Override
    public boolean checkUserLiked(Long userId, Long targetId, String targetType) {
        return likeMapper.checkUserLiked(userId, targetId, targetType) > 0;
    }
} 