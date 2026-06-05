package com.hanfu.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.Comment;
import com.hanfu.entity.CommentLike;
import com.hanfu.mapper.CommentLikeMapper;
import com.hanfu.mapper.CommentMapper;
import com.hanfu.service.CommentService;
import com.hanfu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论服务实现类
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private final CommentMapper commentMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final UserService userService;

    @Override
    public Page<Comment> getComments(Long targetId, String targetType, Integer page, Integer pageSize, String sortBy) {
        Page<Comment> pageParam = new Page<>(page, pageSize);
        return commentMapper.selectCommentPage(pageParam, targetId, targetType, StpUtil.getLoginIdAsLong(), sortBy);
    }

    @Override
    @Transactional
    public Comment addComment(Long targetId, String targetType, String content, Long userId) {
        Comment comment = new Comment();
        comment.setTargetId(targetId);
        comment.setTargetType(targetType);
        comment.setContent(content);
        comment.setUserId(userId);
        comment.setLikeCount(0);
        comment.setReplyCount(0);
        comment.setStatus(1);
        
        save(comment);
        return getById(comment.getId());
    }

    @Override
    @Transactional
    public Comment addReply(Long commentId, String content, Long userId, Long replyTo) {
        Comment parentComment = getById(commentId);
        if (parentComment == null) {
            throw new RuntimeException("评论不存在");
        }

        Comment reply = new Comment();
        reply.setTargetId(parentComment.getTargetId());
        reply.setTargetType(parentComment.getTargetType());
        reply.setContent(content);
        reply.setUserId(userId);
        reply.setParentId(commentId);
        reply.setReplyTo(replyTo);
        reply.setLikeCount(0);
        reply.setReplyCount(0);
        reply.setStatus(1);
        
        save(reply);
        
        // 更新父评论的回复数
        commentMapper.updateReplyCount(commentId);
        
        return getById(reply.getId());
    }

    @Override
    @Transactional
    public boolean deleteComment(Long commentId, Long userId) {
        Comment comment = getById(commentId);
        if (comment == null || !comment.getUserId().equals(userId)) {
            return false;
        }

        // 逻辑删除评论
        comment.setStatus(0);
        updateById(comment);

        // 如果是回复，更新父评论的回复数
        if (comment.getParentId() != null) {
            commentMapper.updateReplyCount(comment.getParentId());
        }

        return true;
    }

    @Override
    @Transactional
    public Comment toggleLike(Long commentId, Long userId) {
        Comment comment = getById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在");
        }

        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<CommentLike>()
            .eq(CommentLike::getCommentId, commentId)
            .eq(CommentLike::getUserId, userId);
        
        CommentLike like = commentLikeMapper.selectOne(wrapper);
        
        if (like == null) {
            // 添加点赞
            like = new CommentLike();
            like.setCommentId(commentId);
            like.setUserId(userId);
            commentLikeMapper.insert(like);
            
            // 更新点赞数
            comment.setLikeCount(comment.getLikeCount() + 1);
        } else {
            // 取消点赞
            commentLikeMapper.delete(wrapper);
            
            // 更新点赞数
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
        }
        
        updateById(comment);
        return getById(commentId);
    }

    @Override
    public Page<Comment> getReplies(Long parentId, Integer page, Integer pageSize) {
        Page<Comment> pageParam = new Page<>(page, pageSize);
        return commentMapper.selectRepliesPage(pageParam, parentId, StpUtil.getLoginIdAsLong());
    }

    @Override
    public int countComments(Long targetId, String targetType) {
        return commentMapper.countComments(targetId, targetType, 1);
    }
} 