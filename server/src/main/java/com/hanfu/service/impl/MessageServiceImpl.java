package com.hanfu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.entity.Message;
import com.hanfu.mapper.MessageMapper;
import com.hanfu.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;

    @Override
    public Message createMessage(Message message) {
        message.setStatus(1); // 直接设置为已通过状态
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        message.setIsDeleted(false);
        messageMapper.insert(message);
        return message;
    }

    @Override
    public Page<Message> getMessageList(Integer page, Integer pageSize, Integer status) {
        Page<Message> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getIsDeleted, false)
               .orderByDesc(Message::getCreateTime);
        return messageMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public Message getMessageById(Long id) {
        return messageMapper.selectById(id);
    }

    @Override
    public boolean updateMessageStatus(Long id, Integer status) {
        Message message = new Message();
        message.setId(id);
        message.setStatus(status);
        message.setUpdateTime(LocalDateTime.now());
        return messageMapper.updateById(message) > 0;
    }

    @Override
    public boolean replyMessage(Long id, String replyContent) {
        Message message = new Message();
        message.setId(id);
        message.setReplyContent(replyContent);
        message.setReplyTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        return messageMapper.updateById(message) > 0;
    }

    @Override
    public boolean deleteMessage(Long id) {
        Message message = new Message();
        message.setId(id);
        message.setIsDeleted(true);
        message.setUpdateTime(LocalDateTime.now());
        return messageMapper.updateById(message) > 0;
    }

    @Override
    public Page<Message> getUserMessages(String userEmail, Integer page, Integer pageSize) {
        Page<Message> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getUserEmail, userEmail)
              .eq(Message::getIsDeleted, false)
              .orderByDesc(Message::getCreateTime);
        return messageMapper.selectPage(pageParam, wrapper);
    }
} 