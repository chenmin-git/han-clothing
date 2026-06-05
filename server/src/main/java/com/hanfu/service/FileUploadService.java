package com.hanfu.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    /**
     * 上传资讯图片
     */
    String uploadNewsImage(MultipartFile file);

    /**
     * 上传汉服图片
     */
    String uploadProductImage(MultipartFile file);

    /**
     * 上传历史图片
     */
    String uploadHistoryImage(MultipartFile file);

    /**
     * 上传名人图片
     */
    String uploadCelebrityImage(MultipartFile file);

    /**
     * 上传活动图片
     */
    String uploadActivityImage(MultipartFile file);

    /**
     * 上传工艺图片
     */
    String uploadCraftImage(MultipartFile file);

    /**
     * 删除文件
     */
    void deleteFile(String filePath);
} 