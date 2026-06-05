package com.hanfu.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.hanfu.service.FileUploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Value("${hanfu.upload.path}")
    private String uploadPath;

    @Value("${hanfu.upload.products}")
    private String productsPath;

    @Value("${hanfu.upload.history}")
    private String historyPath;

    @Value("${hanfu.upload.celebrity}")
    private String celebrityPath;

    @Value("${hanfu.upload.activity}")
    private String activityPath;

    @Value("${hanfu.upload.craft}")
    private String craftPath;

    @Value("${hanfu.upload.news}")
    private String newsPath;

    @Override
    public String uploadNewsImage(MultipartFile file) {
        return uploadFile(file, newsPath, "/upload/news/");
    }

    @Override
    public String uploadProductImage(MultipartFile file) {
        return uploadFile(file, productsPath, "/upload/products/");
    }

    @Override
    public String uploadHistoryImage(MultipartFile file) {
        return uploadFile(file, historyPath, "/upload/history/");
    }

    @Override
    public String uploadCelebrityImage(MultipartFile file) {
        return uploadFile(file, celebrityPath, "/upload/celebrity/");
    }

    @Override
    public String uploadActivityImage(MultipartFile file) {
        return uploadFile(file, activityPath, "/upload/activity/");
    }

    @Override
    public String uploadCraftImage(MultipartFile file) {
        return uploadFile(file, craftPath, "/upload/craft/");
    }

    @Override
    public void deleteFile(String filePath) {
        if (filePath != null && filePath.startsWith("/")) {
            filePath = filePath.substring(1);
        }
        FileUtil.del(filePath);
    }

    /**
     * 通用文件上传方法
     */
    private String uploadFile(MultipartFile file, String uploadPath, String urlPrefix) {
        try {
            // 创建上传目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String suffix = FileUtil.getSuffix(originalFilename);
            String fileName = IdUtil.fastSimpleUUID() + "." + suffix;

            // 保存文件
            File destFile = new File(uploadDir, fileName);
            file.transferTo(destFile);

            // 返回文件访问路径
            return urlPrefix + fileName;
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }
} 