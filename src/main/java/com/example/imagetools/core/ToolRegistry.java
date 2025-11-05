package com.example.imagetools.core;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 工具注册表 - 管理所有已注册的工具
 */
@Service
public class ToolRegistry {
    
    private final Map<String, Tool> tools = new ConcurrentHashMap<>();
    private final Map<ToolCategory, List<Tool>> toolsByCategory = new ConcurrentHashMap<>();
    
    /**
     * 注册工具
     * @param tool 要注册的工具
     */
    public void registerTool(Tool tool) {
        tools.put(tool.getId(), tool);
        
        // 按分类存储
        toolsByCategory.computeIfAbsent(tool.getCategory(), k -> new ArrayList<>()).add(tool);
        
        // 对分类下的工具按名称排序
        toolsByCategory.get(tool.getCategory()).sort(Comparator.comparing(Tool::getName));
    }
    
    /**
     * 注销工具
     * @param toolId 工具ID
     * @return 是否成功注销
     */
    public boolean unregisterTool(String toolId) {
        Tool tool = tools.remove(toolId);
        if (tool != null) {
            List<Tool> categoryTools = toolsByCategory.get(tool.getCategory());
            if (categoryTools != null) {
                categoryTools.removeIf(t -> t.getId().equals(toolId));
                if (categoryTools.isEmpty()) {
                    toolsByCategory.remove(tool.getCategory());
                }
            }
            return true;
        }
        return false;
    }
    
    /**
     * 获取所有工具
     * @return 所有工具列表
     */
    public List<Tool> getAllTools() {
        return new ArrayList<>(tools.values());
    }
    
    /**
     * 根据ID获取工具
     * @param toolId 工具ID
     * @return 工具对象，如果不存在则返回null
     */
    public Tool getTool(String toolId) {
        return tools.get(toolId);
    }
    
    /**
     * 根据分类获取工具
     * @param category 工具分类
     * @return 该分类下的工具列表
     */
    public List<Tool> getToolsByCategory(ToolCategory category) {
        return toolsByCategory.getOrDefault(category, new ArrayList<>());
    }
    
    /**
     * 获取所有分类
     * @return 所有分类列表
     */
    public Collection<ToolCategory> getAllCategories() {
        return new ArrayList<>(toolsByCategory.keySet());
    }
    
    /**
     * 检查工具是否已注册
     * @param toolId 工具ID
     * @return 是否已注册
     */
    public boolean isToolRegistered(String toolId) {
        return tools.containsKey(toolId);
    }
    
    /**
     * 获取可用工具数量
     * @return 工具数量
     */
    public int getToolCount() {
        return tools.size();
    }
}