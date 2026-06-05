package com.hanfu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hanfu.entity.Like;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper extends BaseMapper<Like> {
    
    @Select("SELECT COUNT(*) FROM `user_like` WHERE target_id = #{targetId} AND target_type = #{targetType}")
    Long getLikeCount(@Param("targetId") Long targetId, @Param("targetType") String targetType);
    
    @Select("SELECT COUNT(*) FROM `user_like` WHERE user_id = #{userId} AND target_id = #{targetId} AND target_type = #{targetType}")
    Long checkUserLiked(@Param("userId") Long userId, @Param("targetId") Long targetId, @Param("targetType") String targetType);
} 