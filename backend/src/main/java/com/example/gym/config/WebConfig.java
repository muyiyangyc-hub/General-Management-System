package com.example.gym.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String localPath = "file:D:/Graduation-project/project/uploads/";
        // ================================================

        // 建立映射：当访问 /files/** 时，去 localPath 找文件
        registry.addResourceHandler("/files/**")
                .addResourceLocations(localPath);
    }
}