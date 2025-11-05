package com.example.imagetools.tools.text;

import com.example.imagetools.core.AbstractTool;
import com.example.imagetools.core.ToolCategory;
import org.springframework.stereotype.Component;

/**
 * 文本加密工具
 */
@Component
public class TextEncryptionTool extends AbstractTool {
    
    public TextEncryptionTool() {
        super(
            "text-encryption",
            "文本加密",
            "使用多种算法对文本进行加密，支持AES、DES、RSA等加密方式",
            "bi-lock",
            ToolCategory.TEXT_PROCESSING,
            "1.0.0",
            "/tools/text-encryption"
        );
    }
}