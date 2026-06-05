package com.hanfu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.OrderItem;
import java.math.BigDecimal;
import java.util.List;

/**
 * 订单项服务接口
 */
public interface OrderItemService extends IService<OrderItem> {
    
    /**
     * 获取订单项列表
     */
    List<OrderItem> getOrderItems(Long orderId);
    
    /**
     * 保存订单项列表
     */
    boolean saveOrderItems(List<OrderItem> orderItems);
    
    /**
     * 更新订单项
     */
    boolean updateOrderItem(Long orderId, Long productId, Integer quantity);
    
    /**
     * 删除订单项
     */
    boolean deleteOrderItem(Long orderId, Long productId);
    
    /**
     * 删除订单的所有订单项
     */
    boolean deleteOrderItems(Long orderId);
    
    /**
     * 计算订单总金额
     */
    BigDecimal calculateOrderTotal(Long orderId);
} 