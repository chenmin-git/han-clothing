package com.hanfu.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hanfu.entity.Message;

public interface MessageService {
    // 创建留言
    Message createMessage(Message message);
    
    // 获取留言列表（分页）
    Page<Message> getMessageList(Integer page, Integer pageSize, Integer status);
    
    // 获取单个留言详情
    Message getMessageById(Long id);
    
    // 更新留言状态
    boolean updateMessageStatus(Long id, Integer status);
    
    // 回复留言
    boolean replyMessage(Long id, String replyContent);
    
    // 删除留言
    boolean deleteMessage(Long id);
    
    // 获取用户的留言列表
    Page<Message> getUserMessages(String userEmail, Integer page, Integer pageSize);
} 