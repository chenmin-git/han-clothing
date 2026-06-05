package com.hanfu.controller;

import com.hanfu.common.Result;
import com.hanfu.entity.Region;
import com.hanfu.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/regions")
@RequiredArgsConstructor
public class RegionController {
    
    private final RegionService regionService;
    
    @GetMapping("/provinces")
    public Result<List<Region>> getProvinces() {
        return Result.success(regionService.getProvinces());
    }
    
    @GetMapping("/cities")
    public Result<List<Region>> getCities(@RequestParam Long provinceId) {
        return Result.success(regionService.getCities(provinceId));
    }
    
    @GetMapping("/districts")
    public Result<List<Region>> getDistricts(@RequestParam Long cityId) {
        return Result.success(regionService.getDistricts(cityId));
    }
    
    @GetMapping("/tree")
    public Result<List<Region>> getRegionTree() {
        return Result.success(regionService.getRegionTree());
    }
} 