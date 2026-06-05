package com.hanfu.service.impl;

import com.hanfu.mapper.HanfuProductMapper;
import com.hanfu.mapper.OrderMapper;
import com.hanfu.mapper.UserMapper;
import com.hanfu.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private HanfuProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取总销售额
        Double totalSales = orderMapper.getTotalSales();
        statistics.put("totalSales", totalSales != null ? totalSales : 0.0);
        
        // 获取订单数量
        Long totalOrders = orderMapper.getTotalOrders();
        statistics.put("totalOrders", totalOrders != null ? totalOrders : 0);
        
        // 获取用户数量
        Long totalUsers = userMapper.getTotalUsers();
        statistics.put("totalUsers", totalUsers != null ? totalUsers : 0);
        
        // 获取商品数量
        Long totalProducts = productMapper.getTotalProducts();
        statistics.put("totalProducts", totalProducts != null ? totalProducts : 0);
        
        return statistics;
    }

    @Override
    public List<Map<String, Object>> getSalesRank() {
        // 获取销量排行前10的商品
        return orderMapper.getTopProductsBySales(10);
    }

    @Override
    public List<Map<String, Object>> getSalesTrend(String timeRange) {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate;
        
        // 根据时间范围设置开始时间
        switch (timeRange) {
            case "week":
                startDate = endDate.minusWeeks(1);
                break;
            case "month":
                startDate = endDate.minusMonths(1);
                break;
            case "year":
                startDate = endDate.minusYears(1);
                break;
            default:
                startDate = endDate.minusMonths(1);
        }
        
        // 获取销售趋势数据
        List<Map<String, Object>> salesTrend = orderMapper.getSalesTrend(startDate, endDate);
        
        // 填充空值
        Map<String, Double> salesMap = salesTrend.stream()
            .collect(Collectors.toMap(
                map -> (String) map.get("date"),
                map -> ((Number) map.get("amount")).doubleValue()
            ));
        
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate currentDate = startDate.toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        while (!currentDate.isAfter(endDate.toLocalDate())) {
            String dateStr = currentDate.format(formatter);
            Map<String, Object> data = new HashMap<>();
            data.put("date", dateStr);
            data.put("amount", salesMap.getOrDefault(dateStr, 0.0));
            result.add(data);
            currentDate = currentDate.plusDays(1);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getCategoryDistribution() {
        // 获取分类销售占比数据
        return orderMapper.getCategoryDistribution();
    }

    @Override
    public List<Map<String, Object>> getUserGrowth() {
        LocalDateTime endDate = LocalDateTime.now();
        LocalDateTime startDate = endDate.minusMonths(6); // 获取最近6个月的数据
        
        // 获取用户增长数据
        List<Map<String, Object>> userGrowth = userMapper.getUserGrowth(startDate, endDate);
        
        // 填充空值
        Map<String, Long> growthMap = userGrowth.stream()
            .collect(Collectors.toMap(
                map -> (String) map.get("date"),
                map -> ((Number) map.get("count")).longValue()
            ));
        
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate currentDate = startDate.toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        
        while (!currentDate.isAfter(endDate.toLocalDate())) {
            String dateStr = currentDate.format(formatter);
            Map<String, Object> data = new HashMap<>();
            data.put("date", dateStr);
            data.put("count", growthMap.getOrDefault(dateStr, 0L));
            result.add(data);
            currentDate = currentDate.plusMonths(1);
        }
        
        return result;
    }
} 