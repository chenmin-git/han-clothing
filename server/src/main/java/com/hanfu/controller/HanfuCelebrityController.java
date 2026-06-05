package com.hanfu.controller;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.HanfuCelebrity;
import com.hanfu.service.HanfuCelebrityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/celebrity")
@RequiredArgsConstructor
public class HanfuCelebrityController {
    private final HanfuCelebrityService celebrityService;

    @GetMapping("/list")
    public Result<Page<HanfuCelebrity>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        Page<HanfuCelebrity> page = new Page<>(current, size);
        LambdaQueryWrapper<HanfuCelebrity> wrapper = new LambdaQueryWrapper<>();
        if (name != null) {
            wrapper.like(HanfuCelebrity::getName, name);
        }
        wrapper.eq(HanfuCelebrity::getDeleted, false)
               .orderByDesc(HanfuCelebrity::getCreateTime);
        Page<HanfuCelebrity> result = celebrityService.page(page, wrapper);
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            result.setTotal(celebrityService.count(wrapper));
            result.setPages((result.getTotal() + size - 1) / size);
        }
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<HanfuCelebrity> getById(@PathVariable Long id) {
        return Result.success(celebrityService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody HanfuCelebrity celebrity) {
        celebrityService.save(celebrity);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody HanfuCelebrity celebrity) {
        celebrityService.updateById(celebrity);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        celebrityService.deleteCelebrity(id);
        return Result.success();
    }

    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = celebrityService.uploadImage(file);
        return Result.success(imageUrl);
    }
} 