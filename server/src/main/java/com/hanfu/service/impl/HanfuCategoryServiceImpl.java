package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.HanfuCategory;
import com.hanfu.entity.HanfuProduct;
import com.hanfu.mapper.HanfuCategoryMapper;
import com.hanfu.mapper.HanfuProductMapper;
import com.hanfu.service.HanfuCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HanfuCategoryServiceImpl extends ServiceImpl<HanfuCategoryMapper, HanfuCategory> implements HanfuCategoryService {

    @Autowired
    private HanfuProductMapper productMapper;

    @Override
    public boolean hasRelatedProducts(Long categoryId) {
        LambdaQueryWrapper<HanfuProduct> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HanfuProduct::getCategoryId, categoryId);
        return productMapper.selectCount(queryWrapper) > 0;
    }
} 