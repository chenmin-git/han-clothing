package com.hanfu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hanfu.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 获取用户总数
     */
    @Select("SELECT COUNT(*) FROM `user`")
    Long getTotalUsers();

    /**
     * 获取用户增长数据
     */
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as date, " +
            "COUNT(*) as count " +
            "FROM `user` " +
            "WHERE create_time BETWEEN #{startDate} AND #{endDate} " +
            "GROUP BY DATE_FORMAT(create_time, '%Y-%m') " +
            "ORDER BY date")
    List<Map<String, Object>> getUserGrowth(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);
} 