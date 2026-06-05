package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 通用评论实体
 */
@Data
@TableName("comment")
public class Comment {
    
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 目标ID（可以是主题、商品、历史、工艺等）
     */
    private Long targetId;

    /**
     * 目标类型（topic, history, craft, celebrity等）
     */
    private String targetType;
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 评论者ID
     */
    private Long userId;
    
    /**
     * 父评论ID
     */
    private Long parentId;
    
    /**
     * 回复目标用户ID
     */
    private Long replyTo;
    
    /**
     * 点赞数
     */
    private Integer likeCount;
    
    /**
     * 回复数量
     */
    private Integer replyCount;
    
    /**
     * 状态（1:正常, 0:删除）
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 逻辑删除标记
     */
    @TableLogic
    private Integer deleted;
    
    /**
     * 评论者信息（非数据库字段）
     */
    @TableField(exist = false)
    private User user;
    
    /**
     * 回复目标用户信息（非数据库字段）
     */
    @TableField(exist = false)
    private User replyToUser;
    
    /**
     * 是否已点赞（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isLiked;
} 