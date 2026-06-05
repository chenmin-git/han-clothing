package com.hanfu.dto;

import com.hanfu.entity.OrderItem;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderRequest {
    private Long addressId;
    private String remark;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
    private BigDecimal shippingFee;
    private BigDecimal actualAmount;
    private Integer status;
} 