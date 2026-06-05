package com.hanfu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.entity.ForumTopic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 论坛主题数据访问层
 */
@Mapper
public interface ForumTopicMapper extends BaseMapper<ForumTopic> {
    
    /**
     * 分页查询主题列表
     *
     * @param page 分页参数
     * @param status 状态
     * @return 主题分页列表
     */
    Page<ForumTopic> selectTopicPage(@Param("page") Page<ForumTopic> page, @Param("status") Integer status);
    
    /**
     * 更新评论数量
     *
     * @param id 主题ID
     * @param commentCount 评论数量
     * @return 影响行数
     */
    int updateCommentCount(@Param("id") Long id, @Param("commentCount") Integer commentCount);
    
    /**
     * 增加浏览次数
     *
     * @param id 主题ID
     * @return 影响行数
     */
    int incrementViewCount(@Param("id") Long id);
} 