package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.HanfuActivity;
import com.hanfu.mapper.HanfuActivityMapper;
import com.hanfu.service.HanfuActivityService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class HanfuActivityServiceImpl extends ServiceImpl<HanfuActivityMapper, HanfuActivity> implements HanfuActivityService {
    
    @Override
    public Page<HanfuActivity> getPage(Integer page, Integer pageSize, String title, Integer status) {
        Page<HanfuActivity> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<HanfuActivity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(title), HanfuActivity::getTitle, title);
        queryWrapper.eq(status != null, HanfuActivity::getStatus, status);
        queryWrapper.orderByAsc(HanfuActivity::getSort);
        return this.page(pageInfo, queryWrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, Integer status) {
        HanfuActivity activity = new HanfuActivity();
        activity.setId(id);
        activity.setStatus(status);
        activity.setUpdateTime(LocalDateTime.now());
        return this.updateById(activity);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean joinActivity(Long id) {
        HanfuActivity activity = this.getById(id);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        
        if (activity.getStatus() != 1) {
            throw new RuntimeException("活动未开始或已结束");
        }
        
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动人数已满");
        }
        
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activity.setUpdateTime(LocalDateTime.now());
        return this.updateById(activity);
    }
} 