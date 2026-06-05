package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.HanfuCraft;

public interface HanfuCraftService extends IService<HanfuCraft> {
    
    /**
     * 分页查询汉服制作工艺
     */
    Page<HanfuCraft> getPage(Integer page, Integer pageSize, String title, String dynasty);
    
    /**
     * 更新状态
     */
    boolean updateStatus(Long id, Integer status);
} 