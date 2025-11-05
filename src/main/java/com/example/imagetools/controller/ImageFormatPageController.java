package com.example.imagetools.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 图片格式转换页面控制器
 */
@Controller
@RequestMapping("/tools")
public class ImageFormatPageController {
    
    /**
     * 显示图片格式转换页面
     */
    @GetMapping("/image-format-converter-page")
    public String showImageFormatConverter() {
        return "tools/image-format-converter";
    }
}