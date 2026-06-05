package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.Order;
import com.hanfu.entity.OrderItem;
import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService extends IService<Order> {
    
    /**
     * 创建订单
     */
    Order createOrder(Long userId, List<OrderItem> items, Long addressId, String remark);
    
    /**
     * 获取订单详情
     */
    Order getOrderDetail(Long id);
    
    /**
     * 获取用户订单列表
     */
    Page<Order> getUserOrders(Long userId, Integer page, Integer size, Integer status);
    
    /**
     * 取消订单
     */
    boolean cancelOrder(Long id);
    
    /**
     * 确认收货
     */
    boolean confirmReceipt(Long id);
    
    /**
     * 删除订单
     */
    boolean deleteOrder(Long id);
    
    /**
     * 获取所有订单（管理员）
     */
    Page<Order> getAdminOrders(Integer page, Integer size, String orderNo, String username, Integer status, String startDate, String endDate);
    
    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long id, Integer status);
    
    /**
     * 发货
     */
    boolean shipOrder(Long id, String expressCompany, String expressNo);
} 