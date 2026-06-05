package com.hanfu.service;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hanfu.entity.HanfuHistory;
import org.springframework.web.multipart.MultipartFile;

public interface HanfuHistoryService extends IService<HanfuHistory> {
    String uploadImage(MultipartFile file);
    void deleteHistory(Long id);
} 