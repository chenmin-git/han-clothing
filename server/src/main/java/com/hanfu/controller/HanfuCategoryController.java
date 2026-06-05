package com.hanfu.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.HanfuCategory;
import com.hanfu.service.HanfuCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category")
public class HanfuCategoryController {

    @Autowired
    private HanfuCategoryService categoryService;

    @GetMapping("/page")
    public Result<Page<HanfuCategory>> page(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "name", required = false) String name) {
        Page<HanfuCategory> pageInfo = new Page<>(page, pageSize);
        LambdaQueryWrapper<HanfuCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(name != null, HanfuCategory::getName, name);
        queryWrapper.orderByAsc(HanfuCategory::getSort);
        categoryService.page(pageInfo, queryWrapper);
        return Result.success(pageInfo);
    }

    @GetMapping("/list")
    public Result<Object> list() {
        LambdaQueryWrapper<HanfuCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(HanfuCategory::getSort);
        return Result.success(categoryService.list(queryWrapper));
    }

    @PostMapping
    public Result<String> save(@RequestBody HanfuCategory category) {
        categoryService.save(category);
        return Result.success("新增分类成功");
    }

    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody HanfuCategory category) {
        category.setId(id);
        categoryService.updateById(category);
        return Result.success("修改分类成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        if (categoryService.hasRelatedProducts(id)) {
            return Result.error("当前分类下关联了汉服，不能删除");
        }
        categoryService.removeById(id);
        return Result.success("删除分类成功");
    }
} 