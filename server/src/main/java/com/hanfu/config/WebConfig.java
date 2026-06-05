package com.hanfu.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import java.io.File;

@Configuration
@PropertySource("classpath:application.yml")
public class WebConfig implements WebMvcConfigurer {
    
    @Value("${hanfu.upload.path}")
    private String uploadPath;
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保上传目录存在
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 配置静态资源映射
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath);
        
        // 添加直接访问路径的映射
        registry.addResourceHandler("/history/**")
                .addResourceLocations("file:" + uploadPath + "history/");
        registry.addResourceHandler("/products/**")
                .addResourceLocations("file:" + uploadPath + "products/");
        registry.addResourceHandler("/celebrity/**")
                .addResourceLocations("file:" + uploadPath + "celebrity/");
                
        // 添加默认静态资源映射
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");
    }
} 