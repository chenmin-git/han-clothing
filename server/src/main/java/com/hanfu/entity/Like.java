package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("`user_like`")
public class Like {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long targetId;
    
    private String targetType; // e.g., "product", "comment"
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
} 