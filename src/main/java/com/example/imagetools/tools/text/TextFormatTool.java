package com.example.imagetools.tools.text;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * 文本格式化工具
 */
@Component
public class TextFormatTool extends AbstractTool {
    
    public TextFormatTool() {
        super(
            "text-format",
            "文本格式化",
            "格式化文本内容，支持JSON、XML、SQL等多种格式",
            "bi-code-slash",
            ToolCategory.TEXT_PROCESSING,
            "1.0.0",
            "/tools/text-format"
        );
    }
}