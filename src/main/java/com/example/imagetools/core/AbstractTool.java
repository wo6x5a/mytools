package com.example.imagetools.core;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 抽象工具基类 - 提供工具的默认实现
 */
@Component
public abstract class AbstractTool implements Tool {
    
    protected String id;
    protected String name;
    protected String description;
    protected String icon;
    protected ToolCategory category;
    protected String version;
    protected String route;
    protected boolean available;
    
    protected AbstractTool(String id, String name, String description, String icon, 
                         ToolCategory category, String version, String route) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.category = category;
        this.version = version;
        this.route = route;
        this.available = true;
    }
    
    @Override
    public String getId() {
        return id;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public String getDescription() {
        return description;
    }
    
    @Override
    public String getIcon() {
        return icon;
    }
    
    @Override
    public ToolCategory getCategory() {
        return category;
    }
    
    @Override
    public String getVersion() {
        return version;
    }
    
    @Override
    public String getRoute() {
        return route;
    }
    
    @Override
    public boolean isAvailable() {
        return available;
    }
    
    public void setAvailable(boolean available) {
        this.available = available;
    }
    
    @Override
    public List<String> getRequiredPermissions() {
        // 默认返回空权限列表，子类可以重写此方法
        return java.util.Collections.emptyList();
    }
}