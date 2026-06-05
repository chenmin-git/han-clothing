package com.hanfu.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hanfu.entity.HanfuHistory;
import com.hanfu.mapper.HanfuHistoryMapper;
import com.hanfu.service.FileUploadService;
import com.hanfu.service.HanfuHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class HanfuHistoryServiceImpl extends ServiceImpl<HanfuHistoryMapper, HanfuHistory> implements HanfuHistoryService {

    private final FileUploadService fileUploadService;

    @Override
    public String uploadImage(MultipartFile file) {
        return fileUploadService.uploadHistoryImage(file);
    }

    @Override
    @Transactional
    public void deleteHistory(Long id) {
        HanfuHistory history = this.getById(id);
        if (history != null && history.getImage() != null) {
            fileUploadService.deleteFile(history.getImage());
        }
        this.removeById(id);
    }
} 