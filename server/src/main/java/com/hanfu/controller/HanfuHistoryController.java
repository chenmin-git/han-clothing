package com.hanfu.controller;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.HanfuHistory;
import com.hanfu.service.HanfuHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HanfuHistoryController {

    private final HanfuHistoryService historyService;

    @GetMapping("/list")
    public Result<Page<HanfuHistory>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String title) {
        Page<HanfuHistory> page = new Page<>(current, size);
        LambdaQueryWrapper<HanfuHistory> wrapper = new LambdaQueryWrapper<>();
        if (title != null) {
            wrapper.like(HanfuHistory::getTitle, title);
        }
        wrapper.orderByDesc(HanfuHistory::getCreateTime);
        return Result.success(historyService.page(page, wrapper));
    }

    @GetMapping("/{id}")
    public Result<HanfuHistory> getById(@PathVariable Long id) {
        return Result.success(historyService.getById(id));
    }

    @PostMapping
    public Result<Void> save(@RequestBody HanfuHistory history) {
        historyService.save(history);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody HanfuHistory history) {
        historyService.updateById(history);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        historyService.deleteHistory(id);
        return Result.success();
    }

    @PostMapping("/upload")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = historyService.uploadImage(file);
        return Result.success(imageUrl);
    }
} 