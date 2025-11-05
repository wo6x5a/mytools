package com.example.imagetools.tools.file;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * 文件压缩工具
 */
@Component
public class FileCompressionTool extends AbstractTool {
    
    public FileCompressionTool() {
        super(
            "file-compression",
            "文件压缩",
            "压缩文件大小，支持多种压缩格式和压缩级别设置",
            "bi-file-zip",
            ToolCategory.FILE_CONVERSION,
            "1.0.0",
            "/tools/file-compression"
        );
    }
}