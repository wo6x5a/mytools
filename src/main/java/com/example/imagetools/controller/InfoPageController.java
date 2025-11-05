package com.example.imagetools.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 信息页面控制器
 */
@Controller
public class InfoPageController {
    
    /**
     * 关于页面
     */
    @GetMapping("/about")
    public String about() {
        return "info/about";
    }
    
    /**
     * 联系方式页面
     */
    @GetMapping("/contact")
    public String contact() {
        return "info/contact";
    }
    
    /**
     * 隐私政策页面
     */
    @GetMapping("/privacy")
    public String privacy() {
        return "info/privacy";
    }
}