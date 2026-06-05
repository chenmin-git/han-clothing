package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.Comment;

/**
 * 评论服务接口
 */
public interface CommentService extends IService<Comment> {
    
    /**
     * 获取评论列表
     *
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @param page 页码
     * @param pageSize 每页大小
     * @param sortBy 排序方式
     * @return 评论分页列表
     */
    Page<Comment> getComments(Long targetId, String targetType, Integer page, Integer pageSize, String sortBy);
    
    /**
     * 添加评论
     *
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @param content 评论内容
     * @param userId 用户ID
     * @return 新增的评论
     */
    Comment addComment(Long targetId, String targetType, String content, Long userId);
    
    /**
     * 添加回复
     *
     * @param commentId 评论ID
     * @param content 回复内容
     * @param userId 用户ID
     * @param replyTo 回复目标用户ID
     * @return 新增的回复
     */
    Comment addReply(Long commentId, String content, Long userId, Long replyTo);
    
    /**
     * 删除评论
     *
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean deleteComment(Long commentId, Long userId);
    
    /**
     * 点赞/取消点赞评论
     *
     * @param commentId 评论ID
     * @param userId 用户ID
     * @return 点赞状态和数量
     */
    Comment toggleLike(Long commentId, Long userId);
    
    /**
     * 获取评论回复列表
     *
     * @param parentId 父评论ID
     * @param page 页码
     * @param pageSize 每页大小
     * @return 回复分页列表
     */
    Page<Comment> getReplies(Long parentId, Integer page, Integer pageSize);
    
    /**
     * 统计目标的评论数量
     *
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return 评论数量
     */
    int countComments(Long targetId, String targetType);
} 