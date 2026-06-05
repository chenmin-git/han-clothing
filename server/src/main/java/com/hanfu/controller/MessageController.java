package com.hanfu.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.common.Result;
import com.hanfu.entity.Message;
import com.hanfu.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping
    public Result<Message> createMessage(@RequestBody Message message) {
        return Result.success(messageService.createMessage(message));
    }

    @GetMapping
    public Result<Page<Message>> getMessageList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        return Result.success(messageService.getMessageList(page, pageSize, status));
    }

    @GetMapping("/{id}")
    public Result<Message> getMessageById(@PathVariable Long id) {
        return Result.success(messageService.getMessageById(id));
    }

    @PutMapping("/{id}/status")
    public Result<Boolean> updateMessageStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        return Result.success(messageService.updateMessageStatus(id, status));
    }

    @PutMapping("/{id}/reply")
    public Result<Boolean> replyMessage(
            @PathVariable Long id,
            @RequestParam String replyContent) {
        return Result.success(messageService.replyMessage(id, replyContent));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> deleteMessage(@PathVariable Long id) {
        return Result.success(messageService.deleteMessage(id));
    }

    @GetMapping("/user")
    public Result<Page<Message>> getUserMessages(
            @RequestParam String userEmail,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(messageService.getUserMessages(userEmail, page, pageSize));
    }
} 