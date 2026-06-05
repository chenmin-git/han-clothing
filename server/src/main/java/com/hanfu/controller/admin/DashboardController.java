package com.hanfu.controller.admin;

import com.hanfu.common.Result;
import com.hanfu.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取看板统计数据
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        return Result.success(dashboardService.getStatistics());
    }

    /**
     * 获取销量排行数据
     */
    @GetMapping("/sales-rank")
    public Result<List<Map<String, Object>>> getSalesRank() {
        return Result.success(dashboardService.getSalesRank());
    }

    /**
     * 获取销售趋势数据
     */
    @GetMapping("/sales-trend")
    public Result<List<Map<String, Object>>> getSalesTrend(@RequestParam String timeRange) {
        return Result.success(dashboardService.getSalesTrend(timeRange));
    }

    /**
     * 获取分类占比数据
     */
    @GetMapping("/category-distribution")
    public Result<List<Map<String, Object>>> getCategoryDistribution() {
        return Result.success(dashboardService.getCategoryDistribution());
    }

    /**
     * 获取用户增长数据
     */
    @GetMapping("/user-growth")
    public Result<List<Map<String, Object>>> getUserGrowth() {
        return Result.success(dashboardService.getUserGrowth());
    }
} 