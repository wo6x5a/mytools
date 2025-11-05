package com.example.imagetools.tools.development;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * JSON格式化工具
 */
@Component
public class JsonFormatTool extends AbstractTool {
    
    public JsonFormatTool() {
        super(
            "json-format",
            "JSON格式化",
            "格式化和验证JSON数据，支持压缩、美化、高亮显示",
            "bi-code",
            ToolCategory.DEVELOPMENT,
            "1.0.0",
            "/tools/json-format"
        );
    }
}