package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.ForumTopic;

/**
 * 论坛主题服务接口
 */
public interface ForumTopicService extends IService<ForumTopic> {
    
    /**
     * 创建主题
     *
     * @param topic 主题信息
     * @return 创建的主题
     */
    ForumTopic createTopic(ForumTopic topic);
    
    /**
     * 更新主题
     *
     * @param topic 主题信息
     * @return 更新后的主题
     */
    ForumTopic updateTopic(ForumTopic topic);
    
    /**
     * 删除主题
     *
     * @param id 主题ID
     */
    void deleteTopic(Long id);
    
    /**
     * 获取主题详情
     *
     * @param id 主题ID
     * @return 主题详情
     */
    ForumTopic getTopicDetail(Long id);
    
    /**
     * 分页查询主题列表
     *
     * @param page 页码
     * @param pageSize 每页大小
     * @param status 状态
     * @return 分页结果
     */
    Page<ForumTopic> getTopicPage(Integer page, Integer pageSize, Integer status);
    
    /**
     * 更新主题状态
     *
     * @param id 主题ID
     * @param status 状态
     */
    void updateTopicStatus(Long id, Integer status);
    
    /**
     * 增加浏览次数
     *
     * @param id 主题ID
     */
    void incrementViewCount(Long id);
    
    /**
     * 更新主题评论数
     *
     * @param id 主题ID
     * @param commentCount 评论数量
     */
    void updateCommentCount(Long id, Integer commentCount);
} 