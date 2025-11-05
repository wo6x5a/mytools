package com.example.imagewatermark.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WatermarkConfig {
    
    @Value("${app.upload.dir}")
    private String uploadDir;
    
    @Value("${app.watermark.default-text}")
    private String defaultText;
    
    @Value("${app.watermark.default-font-size}")
    private int defaultFontSize;
    
    @Value("${app.watermark.default-color}")
    private String defaultColor;
    
    @Value("${app.watermark.default-opacity}")
    private double defaultOpacity;
    
    public String getUploadDir() {
        return uploadDir;
    }
    
    public String getDefaultText() {
        return defaultText;
    }
    
    public int getDefaultFontSize() {
        return defaultFontSize;
    }
    
    public String getDefaultColor() {
        return defaultColor;
    }
    
    public double getDefaultOpacity() {
        return defaultOpacity;
    }
}