package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.News;
import com.hanfu.mapper.NewsMapper;
import com.hanfu.service.NewsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;

@Service
public class NewsServiceImpl extends ServiceImpl<NewsMapper, News> implements NewsService {

    @Override
    public Page<News> getNewsList(Integer page, Integer size, String category) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        Page<News> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(News::getStatus, 1); // 只查询已发布的
        
        if (StringUtils.hasText(category)) {
            wrapper.eq(News::getCategory, category);
        }
        
        wrapper.orderByDesc(News::getCreateTime);
        return page(pageParam, wrapper);
    }
    
    @Override
    public Page<News> getNewsListAdmin(Integer page, Integer size, String title, String category, Integer status) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        
        Page<News> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<News> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(title)) {
            wrapper.like(News::getTitle, title);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(News::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(News::getStatus, status);
        }
        
        wrapper.orderByDesc(News::getCreateTime);
        return page(pageParam, wrapper);
    }
    
    @Override
    public News getNewsDetail(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("资讯ID不能为空");
        }
        
        News news = getById(id);
        if (news == null) {
            throw new IllegalArgumentException("资讯不存在");
        }
        
        // 增加浏览量
        baseMapper.incrementViews(id);
        
        return news;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createNews(News news) {
        if (news == null) {
            throw new IllegalArgumentException("资讯信息不能为空");
        }
        
        news.setViews(0);
        news.setCreateTime(LocalDateTime.now());
        news.setUpdateTime(LocalDateTime.now());
        
        save(news);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNews(News news) {
        if (news == null || news.getId() == null) {
            throw new IllegalArgumentException("资讯信息不完整");
        }
        
        News existingNews = getById(news.getId());
        if (existingNews == null) {
            throw new IllegalArgumentException("资讯不存在");
        }
        
        news.setUpdateTime(LocalDateTime.now());
        updateById(news);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNews(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("资讯ID不能为空");
        }
        
        removeById(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateNewsStatus(Long id, Integer status) {
        if (id == null) {
            throw new IllegalArgumentException("资讯ID不能为空");
        }
        if (status == null) {
            throw new IllegalArgumentException("状态不能为空");
        }
        
        News news = new News();
        news.setId(id);
        news.setStatus(status);
        news.setUpdateTime(LocalDateTime.now());
        
        updateById(news);
    }
} 