package com.example.imagetools.config;

import com.example.imagetools.core.Tool;
import com.example.imagetools.core.ToolRegistry;
import com.example.imagetools.tools.image.ImageCompressionTool;
import com.example.imagetools.tools.image.ImageCropTool;
import com.example.imagetools.tools.development.JsonFormatTool;
import com.example.imagetools.tools.file.FileCompressionTool;
import com.example.imagetools.tools.text.TextFormatTool;
import com.example.imagetools.tools.watermark.WatermarkTool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 工具初始化配置
 */
@Configuration
public class ToolInitializationConfig {
    
    @Autowired
    private ToolRegistry toolRegistry;
    
    /**
     * 初始化工具
     */
    @Bean
    public ApplicationRunner initTools() {
        return args -> {
            // 水印工具
            Tool watermarkTool = new WatermarkTool();
            toolRegistry.registerTool(watermarkTool);
            
            // 图片压缩工具
            Tool imageCompressionTool = new ImageCompressionTool();
            toolRegistry.registerTool(imageCompressionTool);
            
            // 图片裁剪工具
            Tool imageCropTool = new ImageCropTool();
            toolRegistry.registerTool(imageCropTool);
            
            // 文件压缩工具
            Tool fileCompressionTool = new FileCompressionTool();
            toolRegistry.registerTool(fileCompressionTool);
            
            // 文本格式化工具
            Tool textFormatTool = new TextFormatTool();
            toolRegistry.registerTool(textFormatTool);
            
            // JSON格式化工具
            Tool jsonFormatTool = new JsonFormatTool();
            toolRegistry.registerTool(jsonFormatTool);
        };
    }
}