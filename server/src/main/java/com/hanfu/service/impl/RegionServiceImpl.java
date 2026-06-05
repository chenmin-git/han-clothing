package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.Region;
import com.hanfu.mapper.RegionMapper;
import com.hanfu.service.RegionService;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements RegionService {
    
    @Override
    public List<Region> getProvinces() {
        return list(new LambdaQueryWrapper<Region>()
            .eq(Region::getLevel, 1)
            .orderByAsc(Region::getCode));
    }
    
    @Override
    public List<Region> getCities(Long provinceId) {
        return list(new LambdaQueryWrapper<Region>()
            .eq(Region::getParentId, provinceId)
            .eq(Region::getLevel, 2)
            .orderByAsc(Region::getCode));
    }
    
    @Override
    public List<Region> getDistricts(Long cityId) {
        return list(new LambdaQueryWrapper<Region>()
            .eq(Region::getParentId, cityId)
            .eq(Region::getLevel, 3)
            .orderByAsc(Region::getCode));
    }
    
    @Override
    public List<Region> getRegionTree() {
        // 获取所有地区数据
        List<Region> allRegions = list(new LambdaQueryWrapper<Region>()
            .orderByAsc(Region::getLevel)
            .orderByAsc(Region::getCode));
        
        // 按父ID分组
        Map<Long, List<Region>> regionMap = allRegions.stream()
            .collect(Collectors.groupingBy(Region::getParentId));
        
        // 构建树形结构
        List<Region> tree = new ArrayList<>();
        for (Region region : allRegions) {
            if (region.getLevel() == 1) {
                tree.add(region);
            }
            List<Region> children = regionMap.get(region.getId());
            if (children != null) {
                region.setChildren(children);
            }
        }
        
        return tree;
    }
} 