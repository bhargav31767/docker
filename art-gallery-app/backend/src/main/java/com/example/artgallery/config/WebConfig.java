package com.example.artgallery.config; // Ensure this package is correct

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
// import org.springframework.web.servlet.config.annotation.CorsRegistry; // <-- Removed
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir}")
    private String uploadDir;

    // The addCorsMappings method has been removed

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Keep your resource handler for file uploads
        String resolvedPath = "file:" + uploadDir + "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(resolvedPath);
    }
}