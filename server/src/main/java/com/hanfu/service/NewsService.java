package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.News;

public interface NewsService extends IService<News> {
    /**
     * 获取资讯列表（前台）
     */
    Page<News> getNewsList(Integer page, Integer size, String category);
    
    /**
     * 获取资讯列表（管理后台）
     */
    Page<News> getNewsListAdmin(Integer page, Integer size, String title, String category, Integer status);
    
    /**
     * 获取资讯详情
     */
    News getNewsDetail(Long id);
    
    /**
     * 创建资讯
     */
    void createNews(News news);
    
    /**
     * 更新资讯
     */
    void updateNews(News news);
    
    /**
     * 删除资讯
     */
    void deleteNews(Long id);
    
    /**
     * 更新资讯状态
     */
    void updateNewsStatus(Long id, Integer status);
} 