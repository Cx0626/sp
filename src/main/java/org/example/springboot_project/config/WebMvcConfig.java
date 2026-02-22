package org.example.springboot_project.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvc配置类：配置静态资源映射
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // 本地文件存储路径
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 配置静态资源映射：前端访问 /uploads/** → 实际访问本地 uploadPath 目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 关键：添加file协议前缀，指向本地目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath);
    }
}