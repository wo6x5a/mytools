package com.example.imagetools.controller;

import com.example.imagetools.model.ToolEntity;
import com.example.imagetools.core.ToolManagerService;
import com.example.imagetools.core.ToolStatistics;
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
 * 工具控制器
 */
@Controller
@RequestMapping("/tools")
public class ToolController {
    
    @Autowired
    private ToolManagerService toolManagerService;
    
    /**
     * 工具详情页面
     */
    @GetMapping("/{toolId}")
    public String toolDetail(@PathVariable String toolId, Model model) {
        ToolEntity tool = toolManagerService.getToolById(toolId);
        
        if (tool == null) {
            return "redirect:/";
        }
        
        model.addAttribute("tool", tool);
        return "tools/tool-detail";
    }
    
    /**
     * 工具分类页面
     */
    @GetMapping("/category/{category}")
    public String categoryPage(@PathVariable String category, Model model) {
        try {
            com.example.imagetools.core.ToolCategory toolCategory = 
                com.example.imagetools.core.ToolCategory.valueOf(category.toUpperCase());
            
            List<ToolEntity> tools = toolManagerService.getToolsByCategory(toolCategory);
            
            model.addAttribute("category", toolCategory);
            model.addAttribute("tools", tools);
            
            return "tools/category";
        } catch (IllegalArgumentException e) {
            return "redirect:/";
        }
    }
    
    /**
     * 工具搜索结果页面
     */
    @GetMapping("/search")
    public String searchResults(@RequestParam("q") String query, Model model) {
        List<ToolEntity> searchResults = toolManagerService.searchTools(query);
        
        model.addAttribute("query", query);
        model.addAttribute("searchResults", searchResults);
        model.addAttribute("resultCount", searchResults.size());
        
        return "tools/search";
    }
}