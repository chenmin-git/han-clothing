package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.HanfuActivity;

public interface HanfuActivityService extends IService<HanfuActivity> {
    
    /**
     * 分页查询汉服活动
     */
    Page<HanfuActivity> getPage(Integer page, Integer pageSize, String title, Integer status);
    
    /**
     * 更新状态
     */
    boolean updateStatus(Long id, Integer status);
    
    /**
     * 参加活动
     */
    boolean joinActivity(Long id);
} 