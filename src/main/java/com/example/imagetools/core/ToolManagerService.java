package com.example.imagetools.core;

import com.example.imagetools.model.ToolEntity;
import com.example.imagetools.service.ToolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 工具管理服务 - 提供工具管理的高级API
 */
@Service
public class ToolManagerService {
    
    @Autowired
    private ToolService toolService;
    
    /**
     * 获取所有可用工具
     * @return 可用工具列表
     */
    public List<ToolEntity> getAvailableTools() {
        return toolService.getEnabledTools();
    }
    
    /**
     * 根据分类获取可用工具
     * @param category 工具分类
     * @return 该分类下的可用工具列表
     */
    public List<ToolEntity> getAvailableToolsByCategory(ToolCategory category) {
        return toolService.getEnabledToolsByCategory(category);
    }
    
    /**
     * 获取工具详情
     * @param toolId 工具ID
     * @return 工具详情
     */
    public Optional<ToolEntity> getToolDetails(String toolId) {
        return toolService.getToolById(toolId);
    }
    
    /**
     * 搜索工具
     * @param keyword 搜索关键词
     * @return 匹配的工具列表
     */
    public List<ToolEntity> searchTools(String keyword) {
        return toolService.searchEnabledTools(keyword);
    }
    
    /**
     * 获取工具统计信息
     * @return 工具统计信息
     */
    public ToolStatistics getToolStatistics() {
        ToolStatistics statistics = new ToolStatistics();
        
        for (ToolCategory category : ToolCategory.values()) {
            int totalTools = toolService.getToolsByCategory(category).size();
            int availableTools = getAvailableToolsByCategory(category).size();
            statistics.addCategoryCount(category, totalTools, availableTools);
        }
        
        statistics.setTotalTools(toolService.getAllTools().size());
        statistics.setTotalAvailableTools(getAvailableTools().size());
        
        return statistics;
    }
    
    /**
     * 注册工具
     * @param tool 要注册的工具
     */
    public void registerTool(ToolEntity tool) {
        toolService.saveTool(tool);
    }
    
    /**
     * 根据分类获取所有工具（包括不可用的）
     * @param category 工具分类
     * @return 该分类下的所有工具列表
     */
    public List<ToolEntity> getToolsByCategory(ToolCategory category) {
        return toolService.getToolsByCategory(category);
    }
    
    /**
     * 获取所有工具（包括不可用的）
     * @return 所有工具列表
     */
    public List<ToolEntity> getAllTools() {
        return toolService.getAllTools();
    }
    
    /**
     * 根据ID获取工具（包括不可用的）
     * @param toolId 工具ID
     * @return 工具对象
     */
    public ToolEntity getToolById(String toolId) {
        Optional<ToolEntity> tool = toolService.getToolById(toolId);
        return tool.orElse(null);
    }
}