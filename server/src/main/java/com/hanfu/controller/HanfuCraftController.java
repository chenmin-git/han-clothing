package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.HanfuCraft;
import com.hanfu.service.HanfuCraftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/craft")
public class HanfuCraftController {
    
    @Autowired
    private HanfuCraftService craftService;
    
    @GetMapping("/page")
    public Result<Page<HanfuCraft>> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "dynasty", required = false) String dynasty) {
        return Result.success(craftService.getPage(page, pageSize, title, dynasty));
    }
    
    @GetMapping("/{id}")
    public Result<HanfuCraft> getById(@PathVariable Long id) {
        return Result.success(craftService.getById(id));
    }
    
    @PostMapping
    public Result<String> save(@RequestBody HanfuCraft craft) {
        craft.setCreateTime(LocalDateTime.now());
        craft.setUpdateTime(LocalDateTime.now());
        craftService.save(craft);
        return Result.success("新增成功");
    }
    
    @PutMapping
    public Result<String> update(@RequestBody HanfuCraft craft) {
        craft.setUpdateTime(LocalDateTime.now());
        craftService.updateById(craft);
        return Result.success("修改成功");
    }
    
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        craftService.removeById(id);
        return Result.success("删除成功");
    }
    
    @PutMapping("/status")
    public Result<String> updateStatus(@RequestParam Long id, @RequestParam Integer status) {
        craftService.updateStatus(id, status);
        return Result.success("状态更新成功");
    }
} 