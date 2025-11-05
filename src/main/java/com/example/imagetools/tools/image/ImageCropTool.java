package com.example.imagetools.tools.image;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * 图片裁剪工具
 */
@Component
public class ImageCropTool extends AbstractTool {
    
    public ImageCropTool() {
        super(
            "image-crop",
            "图片裁剪",
            "裁剪图片到指定尺寸或比例，支持自由裁剪和预设比例",
            "bi-crop",
            ToolCategory.IMAGE_PROCESSING,
            "1.0.0",
            "/tools/image-crop"
        );
    }
}