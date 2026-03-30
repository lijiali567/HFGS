package com.example.hfgs.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 让前端可以通过 `/uploads/<filename>` 访问上传目录中的图片
        Path uploadsDir = Paths.get("uploads").toAbsolutePath().normalize();
        String location = "file:" + uploadsDir.toString() + "/";
        registry.addResourceHandler("/uploads/**")
            .addResourceLocations(location);
    }
}

