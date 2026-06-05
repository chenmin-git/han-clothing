package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("hanfu_product")
public class HanfuProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private Integer sales;
    private String dynasty; // 朝代
    private String style; // 款式
    private String material; // 材质
    private String season; // 适用季节
    private String size; // 尺码
    private String color; // 颜色
    private String images; // 图片URL，多个用逗号分隔
    private String detail; // 汉服详情HTML
    private Integer status; // 0:下架 1:上架

    private Long categoryId;    // 种类ID
    @TableField(exist = false)
    private HanfuCategory category; // 种类信息

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
} 