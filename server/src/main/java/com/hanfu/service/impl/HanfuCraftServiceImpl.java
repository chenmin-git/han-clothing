package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.HanfuCraft;
import com.hanfu.mapper.HanfuCraftMapper;
import com.hanfu.service.HanfuCraftService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class HanfuCraftServiceImpl extends ServiceImpl<HanfuCraftMapper, HanfuCraft> implements HanfuCraftService {
    
    @Override
    public Page<HanfuCraft> getPage(Integer page, Integer pageSize, String title, String dynasty) {
        Page<HanfuCraft> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<HanfuCraft> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StringUtils.hasText(title), HanfuCraft::getTitle, title);
        queryWrapper.eq(StringUtils.hasText(dynasty), HanfuCraft::getDynasty, dynasty);
        queryWrapper.orderByAsc(HanfuCraft::getSort);
        return this.page(pageInfo, queryWrapper);
    }
    
    @Override
    public boolean updateStatus(Long id, Integer status) {
        HanfuCraft craft = new HanfuCraft();
        craft.setId(id);
        craft.setStatus(status);
        craft.setUpdateTime(LocalDateTime.now());
        return this.updateById(craft);
    }
} 