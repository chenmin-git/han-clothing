package com.hanfu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 通用评论数据访问层
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    /**
     * 查询评论列表
     *
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @param userId 当前用户ID
     * @param sortBy 排序方式
     * @return 评论列表
     */
    Page<Comment> selectCommentPage(
        @Param("page") Page<Comment> page,
        @Param("targetId") Long targetId,
        @Param("targetType") String targetType,
        @Param("userId") Long userId,
        @Param("sortBy") String sortBy
    );
    
    /**
     * 查询评论的回复列表
     *
     * @param parentId 父评论ID
     * @param userId 当前用户ID
     * @return 回复列表
     */
    Page<Comment> selectRepliesPage(
        @Param("page") Page<Comment> page,
        @Param("parentId") Long parentId,
        @Param("userId") Long userId
    );
    
    /**
     * 更新评论的回复数量
     *
     * @param commentId 评论ID
     * @return 影响行数
     */
    int updateReplyCount(@Param("commentId") Long commentId);
    
    /**
     * 统计目标的评论数量
     *
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @param status 状态
     * @return 评论数量
     */
    int countComments(
        @Param("targetId") Long targetId,
        @Param("targetType") String targetType,
        @Param("status") Integer status
    );
} 