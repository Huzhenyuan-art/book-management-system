package com.book.management.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    public static final String UPLOAD_PATH = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "avatar" + File.separator;
    public static final String ACCESS_PATH = "/api/public/avatar/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(ACCESS_PATH + "**")
                .addResourceLocations("file:" + UPLOAD_PATH);
    }
}
