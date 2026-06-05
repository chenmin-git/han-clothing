package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.OrderItem;
import com.hanfu.mapper.OrderItemMapper;
import com.hanfu.service.OrderItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderItemServiceImpl extends ServiceImpl<OrderItemMapper, OrderItem> implements OrderItemService {
    
    @Override
    public List<OrderItem> getOrderItems(Long orderId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        return list(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrderItems(List<OrderItem> orderItems) {
        return saveBatch(orderItems);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderItem(Long orderId, Long productId, Integer quantity) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId)
               .eq(OrderItem::getProductId, productId);
        
        OrderItem orderItem = getOne(wrapper);
        if (orderItem == null) {
            return false;
        }
        
        orderItem.setQuantity(quantity);
        orderItem.setSubtotal(orderItem.getPrice().multiply(new BigDecimal(quantity)));
        orderItem.setUpdateTime(LocalDateTime.now());
        
        return updateById(orderItem);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrderItem(Long orderId, Long productId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId)
               .eq(OrderItem::getProductId, productId);
        return remove(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrderItems(Long orderId) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        return remove(wrapper);
    }
    
    @Override
    public BigDecimal calculateOrderTotal(Long orderId) {
        List<OrderItem> orderItems = getOrderItems(orderId);
        return orderItems.stream()
                .map(OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
} 