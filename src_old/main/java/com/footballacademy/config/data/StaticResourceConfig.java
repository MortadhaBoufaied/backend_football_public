package com.footballacademy.config.data;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Exposes the uploads folder as public URLs under /uploads/**
 */
@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    private final FileStorageConfig fileStorageConfig;

    public StaticResourceConfig(FileStorageConfig fileStorageConfig) {
        this.fileStorageConfig = fileStorageConfig;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path base = Paths.get(fileStorageConfig.fileStorageLocation()).toAbsolutePath().normalize();
        String location = base.toUri().toString();
        if (!location.endsWith("/")) location = location + "/";

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location)
                .setCachePeriod(3600);
    }
}






