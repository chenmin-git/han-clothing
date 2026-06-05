package com.hanfu.entity;
import com.hanfu.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HanfuHistory extends BaseEntity {
    
    private String title;
    
    private String content;
    
    private String image;
} 