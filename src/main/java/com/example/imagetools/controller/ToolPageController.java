package com.example.imagetools.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 工具页面控制器 - 处理各种工具页面的路由
 */
@Controller
@RequestMapping("/tools")
public class ToolPageController {
    
    /**
     * 文件压缩工具页面
     */
    @GetMapping("/file-compression")
    public String fileCompressionPage() {
        return "tools/file-compression";
    }
    
    /**
     * JSON格式化工具页面
     */
    @GetMapping("/json-format")
    public String jsonFormatPage() {
        return "tools/json-format";
    }
    
    /**
     * 文本加密工具页面
     */
    @GetMapping("/text-encryption")
    public String textEncryptionPage() {
        return "tools/text-encryption";
    }
    
    /**
     * 文本格式化工具页面
     */
    @GetMapping("/text-format")
    public String textFormatPage() {
        return "tools/text-format";
    }
    
    /**
     * 图片压缩工具页面
     */
    @GetMapping("/image-compression")
    public String imageCompressionPage() {
        return "tools/tool-detail";
    }
    
    /**
     * 图片裁剪工具页面
     */
    @GetMapping("/image-crop")
    public String imageCropPage() {
        return "tools/tool-detail";
    }
    
    /**
     * 图片格式转换工具页面
     */
    @GetMapping("/image-format-converter")
    public String imageFormatConverterPage() {
        return "tools/tool-detail";
    }
}