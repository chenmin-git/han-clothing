package com.hanfu.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.hanfu.common.Result;
import com.hanfu.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.access.path}")
    private String accessPath;

    @PostMapping("/news")
    public Result<String> uploadNewsImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = fileUploadService.uploadNewsImage(file);
        return Result.success(imageUrl);
    }

    @PostMapping("/product")
    public Result<String> uploadProductImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = fileUploadService.uploadProductImage(file);
        return Result.success(imageUrl);
    }

    @PostMapping("/history")
    public Result<String> uploadHistoryImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = fileUploadService.uploadHistoryImage(file);
        return Result.success(imageUrl);
    }

    @PostMapping("/celebrity")
    public Result<String> uploadCelebrityImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = fileUploadService.uploadCelebrityImage(file);
        return Result.success(imageUrl);
    }

    @PostMapping("/activity")
    public Result<String> uploadActivityImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = fileUploadService.uploadActivityImage(file);
        return Result.success(imageUrl);
    }

    @PostMapping("/craft")
    public Result<String> uploadCraftImage(@RequestParam("file") MultipartFile file) {
        String imageUrl = fileUploadService.uploadCraftImage(file);
        return Result.success(imageUrl);
    }

    @DeleteMapping
    public Result<Void> deleteFile(@RequestParam("filePath") String filePath) {
        fileUploadService.deleteFile(filePath);
        return Result.success();
    }

    /**
     * 上传主题内容图片
     */
    @SaCheckLogin
    @PostMapping("/topic/content")
    public Result<String> uploadTopicContentImage(@RequestParam("file") MultipartFile file) {
        try {
            return uploadImage(file, "topic/content");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传主题封面图片
     */
    @SaCheckLogin
    @PostMapping("/topic/cover")
    public Result<String> uploadTopicCoverImage(@RequestParam("file") MultipartFile file) {
        try {
            return uploadImage(file, "topic/cover");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 通用图片上传方法
     */
    private Result<String> uploadImage(MultipartFile file, String subDir) {
        // 检查文件是否为空
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error("只能上传图片文件");
        }

        // 检查文件大小（2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.error("图片大小不能超过2MB");
        }

        try {
            // 生成文件存储路径：上传根目录/子目录/年月日/
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            String fullDir = uploadPath + "/" + subDir + "/" + datePath;
            File dir = new File(fullDir);
            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    return Result.error("创建目录失败");
                }
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

            // 保存文件
            File destFile = new File(fullDir + "/" + fileName);
            file.transferTo(destFile);

            // 返回可访问的URL
            String url = accessPath + "/" + subDir + "/" + datePath + "/" + fileName;
            return Result.success(url);

        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
} 