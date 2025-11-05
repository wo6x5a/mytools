package com.example.imagetools.tools.image;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * 图片格式转换工具
 */
@Component
public class ImageFormatConverterTool extends AbstractTool {
    
    public ImageFormatConverterTool() {
        super(
            "image-format-converter",
            "图片格式转换",
            "转换图片格式，支持JPG、PNG、GIF、WebP等多种格式之间的相互转换",
            "bi-arrow-repeat",
            ToolCategory.IMAGE_PROCESSING,
            "1.0.0",
            "/tools/image-format-converter"
        );
    }
}