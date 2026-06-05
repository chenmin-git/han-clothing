package com.hanfu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hanfu.entity.HanfuProduct;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface HanfuProductMapper extends BaseMapper<HanfuProduct> {
    
    @Select("SELECT COUNT(*) FROM hanfu_product WHERE deleted = 0")
    Long getTotalProducts();
} 