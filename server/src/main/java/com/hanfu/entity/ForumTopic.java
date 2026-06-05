package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.hanfu.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 论坛主题
 */
@Data
@TableName("forum_topic")
@EqualsAndHashCode(callSuper = true)
public class ForumTopic extends BaseEntity {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 主题标题
     */
    private String title;
    
    /**
     * 主题内容
     */
    private String content;
    
    /**
     * 封面图片
     */
    private String coverImage;
    
    /**
     * 发布用户ID
     */
    private Long userId;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 评论数量
     */
    private Integer commentCount;
    
    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;
    
    /**
     * 发布用户信息（非数据库字段）
     */
    @TableField(exist = false)
    private User user;
} 