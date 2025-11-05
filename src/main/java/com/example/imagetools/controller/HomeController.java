package com.example.imagetools.controller;

import com.example.imagetools.core.ToolCategory;
import com.example.imagetools.core.ToolManagerService;
import com.example.imagetools.model.ToolEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

/**
 * 首页控制器
 */
@Controller
@RequestMapping("/home")
public class HomeController {
    
    @Autowired
    private ToolManagerService toolManagerService;
    
    /**
     * 首页
     */
    @GetMapping("/")
    public String home(Model model) {
        // 获取所有分类
        ToolCategory[] categories = ToolCategory.values();
        
        // 为每个分类获取工具
        for (ToolCategory category : categories) {
            List<ToolEntity> tools = toolManagerService.getToolsByCategory(category);
            model.addAttribute(category.name().toLowerCase() + "Tools", tools);
        }
        
        model.addAttribute("categories", categories);
        model.addAttribute("allTools", toolManagerService.getAllTools());
        
        return "index";
    }
    
    /**
     * 关于页面
     */
    @GetMapping("/about")
    public String about() {
        return "about";
    }
}