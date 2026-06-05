package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.Favorite;
import com.hanfu.mapper.FavoriteMapper;
import com.hanfu.service.FavoriteService;
import com.hanfu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    private final UserService userService;
    private final Map<String, Function<Long, ?>> targetCheckers;
    private final Map<String, Function<List<Long>, Page<Object>>> targetLoaders;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favorite(Long targetId, String targetType) {
        // 检查目标是否存在
        Function<Long, ?> checker = targetCheckers.get(targetType);
        if (checker == null) {
            throw new IllegalArgumentException("不支持的目标类型");
        }
        
        Object target = checker.apply(targetId);
        if (target == null) {
            throw new IllegalArgumentException("目标不存在");
        }
        
        // 检查是否已收藏
        if (isFavorited(targetId, targetType)) {
            throw new IllegalArgumentException("已经收藏过该内容");
        }
        
        // 创建收藏记录
        Favorite favorite = new Favorite();
        favorite.setUserId(userService.getCurrentUser().getId());
        favorite.setTargetId(targetId);
        favorite.setTargetType(targetType);
        favorite.setCreateTime(LocalDateTime.now());
        favorite.setUpdateTime(LocalDateTime.now());
        save(favorite);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavorite(Long targetId, String targetType) {
        Long userId = userService.getCurrentUser().getId();
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getTargetId, targetId)
               .eq(Favorite::getTargetType, targetType);
        
        remove(wrapper);
    }

    public boolean isFavorited(Long targetId, String targetType) {
        Long userId = userService.getCurrentUser().getId();
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getTargetId, targetId)
               .eq(Favorite::getTargetType, targetType);

        return count(wrapper) > 0;
    }
    
    @Override
    public <T> Page<T> getFavoriteList(String targetType, Integer page, Integer pageSize, Class<T> targetClass) {
        Long userId = userService.getCurrentUser().getId();
        
        // 获取用户收藏的目标ID列表
        LambdaQueryWrapper<Favorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(Favorite::getUserId, userId)
                      .eq(Favorite::getTargetType, targetType)
                      .select(Favorite::getTargetId);
        List<Favorite> favorites = list(favoriteWrapper);
        
        if (favorites.isEmpty()) {
            return new Page<>(page, pageSize);
        }
        
        // 获取目标ID列表
        List<Long> targetIds = favorites.stream()
                                      .map(Favorite::getTargetId)
                                      .collect(Collectors.toList());
        
        // 使用对应的加载器获取目标列表
        Function<List<Long>, Page<Object>> loader = targetLoaders.get(targetType);
        if (loader == null) {
            throw new IllegalArgumentException("不支持的目标类型");
        }
        
        // 转换并返回结果
        @SuppressWarnings("unchecked")
        Page<T> result = (Page<T>) loader.apply(targetIds);
        return result;
    }

    @Override
    public Map<String, Object> getFavoriteStatus(Long targetId, String targetType) {
        Long userId = userService.getCurrentUser().getId();
        
        // 检查是否已收藏
        LambdaQueryWrapper<Favorite> favoriteWrapper = new LambdaQueryWrapper<>();
        favoriteWrapper.eq(Favorite::getUserId, userId)
                      .eq(Favorite::getTargetId, targetId)
                      .eq(Favorite::getTargetType, targetType);
        boolean isFavorited = count(favoriteWrapper) > 0;
        
        // 获取总收藏数
        LambdaQueryWrapper<Favorite> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(Favorite::getTargetId, targetId)
                   .eq(Favorite::getTargetType, targetType);
        long totalCount = count(countWrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("isFavorited", isFavorited);
        result.put("count", totalCount);
        return result;
    }
} 