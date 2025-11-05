package com.example.imagetools.controller;

import com.example.imagetools.core.ToolCategory;
import com.example.imagetools.core.ToolManagerService;
import com.example.imagetools.core.ToolStatistics;
import com.example.imagetools.model.ToolEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * 主控制器 - 处理首页和导航
 */
@Controller
public class MainController {
    
    @Autowired
    private ToolManagerService toolManagerService;
    
    /**
     * 首页
     */
    @GetMapping("/")
    public String index(Model model) {
        // 获取所有分类
        Collection<ToolCategory> categories = toolManagerService.getToolStatistics().getCategoryCounts().keySet();
        model.addAttribute("categories", categories);
        
        // 获取工具统计信息
        ToolStatistics statistics = toolManagerService.getToolStatistics();
        model.addAttribute("statistics", statistics);
        
        // 获取热门工具（这里简单返回前几个可用工具）
        List<ToolEntity> popularTools = toolManagerService.getAvailableTools().subList(0, 
            Math.min(6, toolManagerService.getAvailableTools().size()));
        model.addAttribute("popularTools", popularTools);
        
        return "index";
    }
    
    /**
     * API: 获取所有工具
     */
    @GetMapping("/api/tools")
    @ResponseBody
    public List<ToolEntity> getAllTools() {
        return toolManagerService.getAvailableTools();
    }
    
    /**
     * API: 根据分类获取工具
     */
    @GetMapping("/api/tools/category/{categoryCode}")
    @ResponseBody
    public List<ToolEntity> getToolsByCategory(@PathVariable String categoryCode) {
        try {
            ToolCategory category = ToolCategory.valueOf(categoryCode.toUpperCase());
            return toolManagerService.getAvailableToolsByCategory(category);
        } catch (IllegalArgumentException e) {
            return List.of();
        }
    }
    
    /**
     * API: 获取工具统计信息
     */
    @GetMapping("/api/tools/statistics")
    @ResponseBody
    public ToolStatistics getToolStatistics() {
        return toolManagerService.getToolStatistics();
    }
}