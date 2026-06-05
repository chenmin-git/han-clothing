package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.Order;
import com.hanfu.entity.OrderItem;
import com.hanfu.entity.HanfuProduct;
import com.hanfu.entity.Address;
import com.hanfu.entity.User;
import com.hanfu.mapper.OrderMapper;
import com.hanfu.service.OrderService;
import com.hanfu.service.HanfuProductService;
import com.hanfu.service.AddressService;
import com.hanfu.service.OrderItemService;
import com.hanfu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.util.StringUtils;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {
    
    @Autowired
    private HanfuProductService productService;
    
    @Autowired
    private AddressService addressService;
    
    @Autowired
    private OrderItemService orderItemService;
    
    @Autowired
    private UserService userService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Long userId, List<OrderItem> items, Long addressId, String remark) {
        // 1. 获取收货地址
        Address address = addressService.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("收货地址不存在");
        }
        
        // 2. 验证商品库存并设置商品信息
        for (OrderItem item : items) {
            HanfuProduct product = productService.getById(item.getProductId());
            if (product == null || product.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("汉服库存不足");
            }
            // 设置商品信息
            item.setProductName(product.getName());
            item.setProductImage(product.getImages());
            item.setPrice(product.getPrice());
            // 计算小计金额
            item.setSubtotal(product.getPrice().multiply(new BigDecimal(item.getQuantity())));
        }
        
        // 3. 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(generateOrderNo());
        order.setTotalAmount(items.stream()
            .map(OrderItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add));
        order.setShippingFee(order.getTotalAmount().compareTo(new BigDecimal("99")) > 0 ? 
            BigDecimal.ZERO : new BigDecimal("10.00"));
        order.setActualAmount(order.getTotalAmount().add(order.getShippingFee()));
        order.setShippingAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setRemark(remark);
        order.setStatus(1); // 已付款
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        save(order);
        
        // 4. 创建订单项
        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            item.setCreateTime(LocalDateTime.now());
            item.setUpdateTime(LocalDateTime.now());
            orderItemService.save(item);
            
            // 5. 更新汉服库存
            productService.updateStock(item.getProductId(),
                productService.getById(item.getProductId()).getStock() - item.getQuantity());
        }
        
        return order;
    }
    
    @Override
    public Order getOrderDetail(Long id) {
        return getById(id);
    }
    
    @Override
    public Page<Order> getUserOrders(Long userId, Integer page, Integer size, Integer status) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        
        // 获取分页数据
        Page<Order> orderPage = page(pageParam, wrapper);
        
        // 获取订单项信息
        if (orderPage.getRecords() != null && !orderPage.getRecords().isEmpty()) {
            for (Order order : orderPage.getRecords()) {
                List<OrderItem> items = orderItemService.getOrderItems(order.getId());
                order.setItems(items);
            }
        }
        
        return orderPage;
    }

    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long id) {
        Order order = getById(id);
        if (order == null || order.getStatus() != 0) {
            throw new IllegalArgumentException("订单状态不正确");
        }
        
        // 恢复汉服库存
        List<OrderItem> items = orderItemService.list(
            new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, id)
        );
        for (OrderItem item : items) {
            HanfuProduct product = productService.getById(item.getProductId());
            productService.updateStock(item.getProductId(), product.getStock() + item.getQuantity());
        }
        
        order.setStatus(4); // 已取消
        order.setCancellationTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        return updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmReceipt(Long id) {
        Order order = getById(id);
        if (order == null || order.getStatus() != 2) {
            throw new IllegalArgumentException("订单状态不正确");
        }
        
        order.setStatus(3); // 已完成
        order.setCompletionTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        return updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrder(Long id) {
        Order order = getById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        // 删除订单项
        orderItemService.deleteOrderItems(id);
        
        // 删除订单
        return removeById(id);
    }

    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateOrderStatus(Long id, Integer status) {
        Order order = getById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        
        // 根据状态更新相应时间
        switch (status) {
            case 2: // 已发货
                order.setShippingTime(LocalDateTime.now());
                break;
            case 3: // 已完成
                order.setCompletionTime(LocalDateTime.now());
                break;
            case 4: // 已取消
                order.setCancellationTime(LocalDateTime.now());
                break;
        }
        
        return updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean shipOrder(Long id, String expressCompany, String expressNo) {
        Order order = getById(id);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (order.getStatus() != 1) { // 1: 已付款
            throw new IllegalArgumentException("订单状态不正确");
        }
        
        order.setStatus(2); // 2: 已发货
        order.setExpressCompany(expressCompany);
        order.setExpressNo(expressNo);
        order.setShippingTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        return updateById(order);
    }

    @Override
    public Page<Order> getAdminOrders(Integer page, Integer size, String orderNo, String username, Integer status, String startDate, String endDate) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        // 添加查询条件
        if (StringUtils.hasText(orderNo)) {
            wrapper.like(Order::getOrderNo, orderNo);
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(Order::getCreateTime, startDate + " 00:00:00");
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(Order::getCreateTime, endDate + " 23:59:59");
        }
        
        // 如果有用户名查询条件，需要先查询用户ID
        if (StringUtils.hasText(username)) {
            List<Long> userIds = userService.getUserIdsByUsername(username);
            if (!userIds.isEmpty()) {
                wrapper.in(Order::getUserId, userIds);
            } else {
                // 如果没有找到用户，返回空结果
                return new Page<>(page, size);
            }
        }
        
        wrapper.orderByDesc(Order::getCreateTime);
        
        // 获取分页数据
        Page<Order> orderPage = page(pageParam, wrapper);
        
        // 获取订单项信息和用户信息
        if (orderPage.getRecords() != null && !orderPage.getRecords().isEmpty()) {
            for (Order order : orderPage.getRecords()) {
                // 设置订单项信息
                List<OrderItem> items = orderItemService.getOrderItems(order.getId());
                order.setItems(items);
                
                // 设置用户信息
                User user = userService.getById(order.getUserId());
                if (user != null) {
                    order.setUsername(user.getUsername());
                }
            }
        }
        
        return orderPage;
    }
    
    private String generateOrderNo() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }
} 