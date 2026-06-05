package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.Favorite;

import java.util.Map;

/**
 * 通用收藏服务
 */
public interface FavoriteService extends IService<Favorite> {
    
    /**
     * 添加收藏
     *
     * @param targetId   目标ID
     * @param targetType 目标类型
     */
    void favorite(Long targetId, String targetType);
    
    /**
     * 取消收藏
     *
     * @param targetId   目标ID
     * @param targetType 目标类型
     */
    void unfavorite(Long targetId, String targetType);
    
    /**
     * 检查是否已收藏并返回收藏数
     *
     * @param targetId   目标ID
     * @param targetType 目标类型
     * @return Map包含是否收藏(isFavorited)和收藏总数(count)
     */
    Map<String, Object> getFavoriteStatus(Long targetId, String targetType);
    
    /**
     * 获取用户的收藏列表
     *
     * @param targetType 目标类型
     * @param page      页码
     * @param pageSize  每页大小
     * @return 收藏列表
     */
    <T> Page<T> getFavoriteList(String targetType, Integer page, Integer pageSize, Class<T> targetClass);
} 