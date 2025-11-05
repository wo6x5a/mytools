package com.example.imagetools.core;

import java.util.List;

/**
 * 工具接口 - 所有工具必须实现此接口
 */
public interface Tool {
    
    /**
     * 获取工具的唯一标识符
     * @return 工具ID
     */
    String getId();
    
    /**
     * 获取工具名称
     * @return 工具名称
     */
    String getName();
    
    /**
     * 获取工具描述
     * @return 工具描述
     */
    String getDescription();
    
    /**
     * 获取工具图标
     * @return 工具图标
     */
    String getIcon();
    
    /**
     * 获取工具分类
     * @return 工具分类
     */
    ToolCategory getCategory();
    
    /**
     * 获取工具版本
     * @return 工具版本
     */
    String getVersion();
    
    /**
     * 获取工具路由路径
     * @return 路由路径
     */
    String getRoute();
    
    /**
     * 检查工具是否可用
     * @return 是否可用
     */
    boolean isAvailable();
    
    /**
     * 获取工具所需的权限列表
     * @return 权限列表
     */
    List<String> getRequiredPermissions();
}