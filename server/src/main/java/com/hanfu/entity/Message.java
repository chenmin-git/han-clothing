package com.hanfu.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("message")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String content;
    private String userName;
    private String userEmail;
    private Integer status; // 0: 待审核, 1: 已通过, 2: 已拒绝
    private String replyContent;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime replyTime;
    private Boolean isDeleted;
} 