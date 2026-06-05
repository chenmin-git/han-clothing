package com.hanfu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hanfu.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 获取总销售额
     */
    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM `order` WHERE status = 1")
    Double getTotalSales();

    /**
     * 获取订单总数
     */
    @Select("SELECT COUNT(*) FROM `order` WHERE status = 1")
    Long getTotalOrders();

    /**
     * 获取销量排行前N的商品
     */
    @Select("SELECT p.name, SUM(oi.quantity) as sales " +
            "FROM `order_item` oi " +
            "JOIN `hanfu_product` p ON oi.product_id = p.id " +
            "JOIN `order` o ON oi.order_id = o.id " +
            "WHERE o.status = 1 " +
            "GROUP BY p.id, p.name " +
            "ORDER BY sales DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> getTopProductsBySales(@Param("limit") int limit);

    /**
     * 获取销售趋势数据
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m-%d') as date, " +
            "SUM(total_amount) as amount " +
            "FROM `order` " +
            "WHERE status = 1 " +
            "AND create_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m-%d') " +
            "ORDER BY date")
    List<Map<String, Object>> getSalesTrend(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    /**
     * 获取分类销售占比数据
     */
    @Select("SELECT c.name, SUM(oi.quantity * oi.price) as value " +
            "FROM `order_item` oi " +
            "JOIN `hanfu_product` p ON oi.product_id = p.id " +
            "JOIN `hanfu_category` c ON p.category_id = c.id " +
            "JOIN `order` o ON oi.order_id = o.id " +
            "WHERE o.status = 1 " +
            "GROUP BY c.id, c.name")
    List<Map<String, Object>> getCategoryDistribution();
} 