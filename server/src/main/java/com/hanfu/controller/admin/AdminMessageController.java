package com.hanfu.controller.admin;

import com.hanfu.common.Result;
import com.hanfu.entity.Message;
import com.hanfu.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin/message")
public class AdminMessageController {

    @Autowired
    private MessageService messageService;

    @GetMapping("/list")
    public Result getMessageList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(messageService.getMessageList(page, pageSize,1));
    }

    @PostMapping("/reply")
    public Result replyMessage(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        String replyContent = params.get("replyContent").toString();
        messageService.replyMessage(id, replyContent);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result deleteMessage(@PathVariable Long id) {
        messageService.deleteMessage(id);
        return Result.success();
    }
} 