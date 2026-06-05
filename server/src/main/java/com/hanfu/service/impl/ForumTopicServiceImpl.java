package com.hanfu.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.ForumTopic;
import com.hanfu.mapper.ForumTopicMapper;
import com.hanfu.service.ForumTopicService;
import com.hanfu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 论坛主题服务实现类
 */
@Service
@RequiredArgsConstructor
public class ForumTopicServiceImpl extends ServiceImpl<ForumTopicMapper, ForumTopic> implements ForumTopicService {
    
    private final UserService userService;
    private final ForumTopicMapper topicMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ForumTopic createTopic(ForumTopic topic) {
        // 设置默认值
        topic.setUserId(userService.getCurrentUser().getId());
        topic.setViewCount(0);
        topic.setCommentCount(0);
        topic.setStatus(1);
        topic.setCreateTime(LocalDateTime.now());
        topic.setUpdateTime(LocalDateTime.now());
        
        // 保存主题
        save(topic);
        return topic;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ForumTopic updateTopic(ForumTopic topic) {
        // 验证主题是否存在
        ForumTopic existingTopic = getById(topic.getId());
        if (existingTopic == null) {
            throw new IllegalArgumentException("主题不存在");
        }
        
        // 验证是否有权限修改
        if (!existingTopic.getUserId().equals(userService.getCurrentUser().getId())) {
            throw new IllegalArgumentException("无权修改该主题");
        }
        
        // 更新主题
        topic.setUpdateTime(LocalDateTime.now());
        updateById(topic);
        return topic;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTopic(Long id) {
        // 验证主题是否存在
        ForumTopic topic = getById(id);
        if (topic == null) {
            throw new IllegalArgumentException("主题不存在");
        }
        
        // 验证是否有权限删除
        if (!topic.getUserId().equals(userService.getCurrentUser().getId())) {
            throw new IllegalArgumentException("无权删除该主题");
        }
        
        // 删除主题
        removeById(id);
    }
    
    @Override
    public ForumTopic getTopicDetail(Long id) {
        // 获取主题详情
        ForumTopic topic = getById(id);
        if (topic == null) {
            throw new IllegalArgumentException("主题不存在");
        }
        
        // 增加浏览次数
        incrementViewCount(id);
        
        return topic;
    }
    
    @Override
    public Page<ForumTopic> getTopicPage(Integer page, Integer pageSize, Integer status) {
        return baseMapper.selectTopicPage(new Page<>(page, pageSize), status);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTopicStatus(Long id, Integer status) {
        // 验证主题是否存在
        ForumTopic topic = getById(id);
        if (topic == null) {
            throw new IllegalArgumentException("主题不存在");
        }
        
        // 更新状态
        ForumTopic updateTopic = new ForumTopic();
        updateTopic.setId(id);
        updateTopic.setStatus(status);
        updateTopic.setUpdateTime(LocalDateTime.now());
        updateById(updateTopic);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementViewCount(Long id) {
        baseMapper.incrementViewCount(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCommentCount(Long id, Integer commentCount) {
        // 验证主题是否存在
        ForumTopic topic = getById(id);
        if (topic == null) {
            throw new IllegalArgumentException("主题不存在");
        }
        
        // 更新评论数
        ForumTopic updateTopic = new ForumTopic();
        updateTopic.setId(id);
        updateTopic.setCommentCount(commentCount);
        updateTopic.setUpdateTime(LocalDateTime.now());
        updateById(updateTopic);
    }
} 