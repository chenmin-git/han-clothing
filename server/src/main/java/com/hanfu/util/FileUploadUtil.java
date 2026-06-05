package com.hanfu.util;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Component
public class FileUploadUtil {

    @Value("${hanfu.upload.path}")
    private String uploadPath;

    @Value("${hanfu.upload.products}")
    private String productsPath;

    @Value("${hanfu.upload.history}")
    private String historyPath;

    @Value("${hanfu.upload.celebrity}")
    private String celebrityPath;

    /**
     * 上传汉服图片
     */
    public String uploadProductImage(MultipartFile file) throws IOException {
        return uploadFile(file, productsPath, "/upload/products/");
    }

    /**
     * 上传历史图片
     */
    public String uploadHistoryImage(MultipartFile file) throws IOException {
        return uploadFile(file, historyPath, "/upload/history/");
    }

    /**
     * 上传名人图片
     */
    public String uploadCelebrityImage(MultipartFile file) throws IOException {
        return uploadFile(file, celebrityPath, "/upload/celebrity/");
    }

    /**
     * 通用文件上传方法
     */
    private String uploadFile(MultipartFile file, String uploadPath, String urlPrefix) throws IOException {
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
    }

    /**
     * 删除文件
     */
    public void deleteFile(String filePath) {
        if (filePath != null && filePath.startsWith("/")) {
            filePath = filePath.substring(1);
        }
        FileUtil.del(filePath);
    }
} 