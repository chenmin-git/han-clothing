package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.Order;
import com.hanfu.entity.OrderItem;
import com.hanfu.service.OrderService;
import com.hanfu.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @PostMapping("/create")
    public Result<Order> createOrder(@RequestBody CreateOrderRequest request) {
        // 获取当前登录用户
        Long userId = userService.getCurrentUser().getId();
        return Result.success(orderService.createOrder(userId, request.getItems(), request.getAddressId(), request.getRemark()));
    }

    @GetMapping
    public Result<Page<Order>> getOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        // 获取当前登录用户
        Long userId = userService.getCurrentUser().getId();
        return Result.success(orderService.getUserOrders(userId, page, size, status));
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderDetail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }

    @PostMapping("/{id}/cancel")
    public Result<Boolean> cancelOrder(@PathVariable Long id) {
        return Result.success(orderService.cancelOrder(id));
    }

    @PostMapping("/{id}/confirm")
    public Result<Boolean> confirmOrder(@PathVariable Long id) {
        return Result.success(orderService.confirmReceipt(id));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteOrder(@PathVariable Long id) {
        return Result.success(orderService.deleteOrder(id));
    }

    // 管理员接口
    @GetMapping("/admin/list")
    public Result<Page<Order>> getAdminOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        return Result.success(orderService.getAdminOrders(page, size, orderNo, username, status, startDate, endDate));
    }

    @PutMapping("/admin/{id}/status")
    public Result<Boolean> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        return Result.success(orderService.updateOrderStatus(id, status));
    }

    @PutMapping("/admin/{id}/ship")
    public Result<Boolean> shipOrder(
            @PathVariable Long id,
            @RequestBody ShipOrderRequest request) {
        return Result.success(orderService.shipOrder(id, request.getExpressCompany(), request.getExpressNo()));
    }
}

// 新增请求对象类
class CreateOrderRequest {
    private Long addressId;
    private String remark;
    private List<OrderItem> items;
    private BigDecimal totalAmount;
    private BigDecimal shippingFee;
    private BigDecimal actualAmount;
    private Integer status;

    // Getters and setters
    public Long getAddressId() {
        return addressId;
    }

    public void setAddressId(Long addressId) {
        this.addressId = addressId;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getShippingFee() {
        return shippingFee;
    }

    public void setShippingFee(BigDecimal shippingFee) {
        this.shippingFee = shippingFee;
    }

    public BigDecimal getActualAmount() {
        return actualAmount;
    }

    public void setActualAmount(BigDecimal actualAmount) {
        this.actualAmount = actualAmount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}

// 发货请求对象类
class ShipOrderRequest {
    private String expressCompany;
    private String expressNo;

    public String getExpressCompany() {
        return expressCompany;
    }

    public void setExpressCompany(String expressCompany) {
        this.expressCompany = expressCompany;
    }

    public String getExpressNo() {
        return expressNo;
    }

    public void setExpressNo(String expressNo) {
        this.expressNo = expressNo;
    }
} 