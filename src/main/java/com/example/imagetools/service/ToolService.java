package com.example.imagetools.service;

import com.example.imagetools.model.ToolEntity;
import com.example.imagetools.repository.ToolRepository;
import com.example.imagetools.core.ToolCategory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 工具服务类
 */
@Service
public class ToolService {
    
    private final ToolRepository toolRepository;
    
    @Autowired
    public ToolService(ToolRepository toolRepository) {
        this.toolRepository = toolRepository;
    }
    
    /**
     * 获取所有工具
     * 
     * @return 工具列表
     */
    public List<ToolEntity> getAllTools() {
        return toolRepository.findAll();
    }
    
    /**
     * 根据ID获取工具
     * 
     * @param id 工具ID
     * @return 工具
     */
    public Optional<ToolEntity> getToolById(String id) {
        return Optional.ofNullable(toolRepository.findByToolId(id));
    }
    
    /**
     * 根据分类获取工具
     * 
     * @param category 分类
     * @return 工具列表
     */
    public List<ToolEntity> getToolsByCategory(ToolCategory category) {
        return toolRepository.findByCategory(category);
    }
    
    /**
     * 搜索工具
     * 
     * @param keyword 关键词
     * @return 工具列表
     */
    public List<ToolEntity> searchTools(String keyword) {
        return toolRepository.findByNameContainingOrDescriptionContaining(keyword);
    }
    
    /**
     * 保存工具
     * 
     * @param tool 工具
     * @return 保存的工具
     */
    public ToolEntity saveTool(ToolEntity tool) {
        return toolRepository.save(tool);
    }
    
    /**
     * 删除工具
     * 
     * @param id 工具ID
     */
    public void deleteTool(String id) {
        Optional<ToolEntity> tool = getToolById(id);
        tool.ifPresent(t -> toolRepository.deleteById(t.getId()));
    }
    
    /**
     * 检查工具是否存在
     * 
     * @param id 工具ID
     * @return 是否存在
     */
    public boolean toolExists(String id) {
        return toolRepository.existsByToolId(id);
    }
    
    /**
     * 启用/禁用工具
     * 
     * @param id 工具ID
     * @param enabled 是否启用
     */
    public void toggleTool(String id, boolean enabled) {
        Optional<ToolEntity> tool = getToolById(id);
        tool.ifPresent(t -> {
            t.setEnabled(enabled);
            toolRepository.save(t);
        });
    }
    
    /**
     * 获取启用的工具
     * 
     * @return 启用的工具列表
     */
    public List<ToolEntity> getEnabledTools() {
        return toolRepository.findByEnabledTrue();
    }
    
    /**
     * 根据分类获取启用的工具
     * 
     * @param category 分类
     * @return 启用的工具列表
     */
    public List<ToolEntity> getEnabledToolsByCategory(ToolCategory category) {
        return toolRepository.findByCategoryAndEnabled(category, true);
    }
    
    /**
     * 搜索启用的工具
     * 
     * @param keyword 关键词
     * @return 启用的工具列表
     */
    public List<ToolEntity> searchEnabledTools(String keyword) {
        return toolRepository.findByNameContainingOrDescriptionContainingAndEnabled(keyword, true);
    }
}