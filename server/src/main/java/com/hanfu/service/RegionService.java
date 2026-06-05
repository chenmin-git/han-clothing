package com.hanfu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.Region;
import java.util.List;

/**
 * 地区服务接口
 */
public interface RegionService extends IService<Region> {
    
    /**
     * 获取所有省份
     * @return 省份列表
     */
    List<Region> getProvinces();
    
    /**
     * 获取指定省份的城市列表
     * @param provinceId 省份ID
     * @return 城市列表
     */
    List<Region> getCities(Long provinceId);
    
    /**
     * 获取指定城市的区县列表
     * @param cityId 城市ID
     * @return 区县列表
     */
    List<Region> getDistricts(Long cityId);
    
    /**
     * 获取完整的地区树形结构
     * @return 地区树形结构
     */
    List<Region> getRegionTree();
} 