package com.example.imagetools.core;

import java.util.HashMap;
import java.util.Map;

/**
 * 工具统计信息
 */
public class ToolStatistics {
    private int totalTools;
    private int totalAvailableTools;
    private Map<ToolCategory, CategoryCount> categoryCounts = new HashMap<>();
    
    public int getTotalTools() {
        return totalTools;
    }
    
    public void setTotalTools(int totalTools) {
        this.totalTools = totalTools;
    }
    
    public int getTotalAvailableTools() {
        return totalAvailableTools;
    }
    
    public void setTotalAvailableTools(int totalAvailableTools) {
        this.totalAvailableTools = totalAvailableTools;
    }
    
    public Map<ToolCategory, CategoryCount> getCategoryCounts() {
        return categoryCounts;
    }
    
    public void setCategoryCounts(Map<ToolCategory, CategoryCount> categoryCounts) {
        this.categoryCounts = categoryCounts;
    }
    
    public void addCategoryCount(ToolCategory category, int total, int available) {
        categoryCounts.put(category, new CategoryCount(total, available));
    }
    
    /**
     * 分类统计信息
     */
    public static class CategoryCount {
        private int total;
        private int available;
        
        public CategoryCount(int total, int available) {
            this.total = total;
            this.available = available;
        }
        
        public int getTotal() {
            return total;
        }
        
        public void setTotal(int total) {
            this.total = total;
        }
        
        public int getAvailable() {
            return available;
        }
        
        public void setAvailable(int available) {
            this.available = available;
        }
    }
}