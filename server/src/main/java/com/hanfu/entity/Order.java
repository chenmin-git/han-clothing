package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String orderNo;
    
    private BigDecimal totalAmount;
    
    private BigDecimal shippingFee;
    
    private BigDecimal actualAmount;
    
    private String shippingAddress;
    
    private String receiverName;
    
    private String receiverPhone;
    
    private String remark;
    
    private Integer status; // 0-待付款，1-已付款，2-已发货，3-已完成，4-已取消
    
    private String paymentMethod;
    
    private String trackingNumber; // 物流单号
    
    private LocalDateTime paymentTime;
    
    private LocalDateTime shippingTime;
    
    private LocalDateTime completionTime;
    
    private LocalDateTime cancellationTime;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    /**
     * 快递公司
     */
    private String expressCompany;

    /**
     * 快递单号
     */
    private String expressNo;

    /**
     * 用户名（非数据库字段）
     */
    @TableField(exist = false)
    private String username;

    /**
     * 订单项列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<OrderItem> items;
} 