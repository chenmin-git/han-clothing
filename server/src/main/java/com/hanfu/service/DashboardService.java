package com.hanfu.service;

import java.util.List;
import java.util.Map;

public interface DashboardService {
    /**
     * 获取看板统计数据
     */
    Map<String, Object> getStatistics();

    /**
     * 获取销量排行数据
     */
    List<Map<String, Object>> getSalesRank();

    /**
     * 获取销售趋势数据
     */
    List<Map<String, Object>> getSalesTrend(String timeRange);

    /**
     * 获取分类占比数据
     */
    List<Map<String, Object>> getCategoryDistribution();

    /**
     * 获取用户增长数据
     */
    List<Map<String, Object>> getUserGrowth();
} 