package com.hanfu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.HanfuCategory;

public interface HanfuCategoryService extends IService<HanfuCategory> {
    
    /**
     * 检查是否存在关联的汉服
     * @param categoryId 种类ID
     * @return 是否存在关联汉服
     */
    boolean hasRelatedProducts(Long categoryId);
} 