package com.example.imagetools.tools.watermark;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 水印工具实现
 */
@Component
public class WatermarkTool extends AbstractTool {
    
    public WatermarkTool() {
        super(
            "watermark", 
            "图片水印工具", 
            "为图片添加自定义文字水印，支持调整字体、颜色、透明度和位置", 
            "bi-droplet", 
            ToolCategory.IMAGE_PROCESSING, 
            "1.0.0", 
            "/tools/watermark"
        );
    }
    
    @Override
    public List<String> getRequiredPermissions() {
        return Arrays.asList("file.upload", "file.download");
    }
}