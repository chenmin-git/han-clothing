package com.hanfu.entity;
import com.hanfu.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HanfuCelebrity extends BaseEntity {
    
    private String name;
    
    private String description;
    
    private String image;
} 