package com.example.imagetools.tools.image;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * 图片压缩工具
 */
@Component
public class ImageCompressionTool extends AbstractTool {
    
    public ImageCompressionTool() {
        super(
            "image-compression",
            "图片压缩",
            "压缩图片文件大小，支持多种压缩算法和格式",
            "bi-image",
            ToolCategory.IMAGE_PROCESSING,
            "1.0.0",
            "/tools/image-compression"
        );
    }
}