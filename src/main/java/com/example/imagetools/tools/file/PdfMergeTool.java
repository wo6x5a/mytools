package com.example.imagetools.tools.file;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * PDF合并工具
 */
@Component
public class PdfMergeTool extends AbstractTool {
    
    public PdfMergeTool() {
        super(
            "pdf-merge",
            "PDF合并",
            "将多个PDF文件合并为一个文件，支持拖拽排序和页面选择",
            "bi-file-earmark-pdf",
            ToolCategory.FILE_CONVERSION,
            "1.0.0",
            "/tools/pdf-merge"
        );
    }
}