package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通用收藏表
 */
@Data
@TableName("favorite")
public class Favorite {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 目标ID
     */
    private Long targetId;
    
    /**
     * 目标类型（activity: 活动, product: 商品, etc.）
     */
    private String targetType;

    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
} 