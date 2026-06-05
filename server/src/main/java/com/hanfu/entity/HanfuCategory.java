package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("hanfu_category")
public class HanfuCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;        // 种类名称
    private String code;        // 种类编码
    private String description; // 种类描述
    private Integer sort;       // 排序号
    private Integer status;     // 状态：0-禁用，1-启用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
} 