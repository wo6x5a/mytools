package com.example.imagetools.core;

/**
 * 工具分类枚举
 */
public enum ToolCategory {
    IMAGE_PROCESSING("图片处理", "image", "bi-image"),
    FILE_CONVERSION("文件转换", "conversion", "bi-arrow-repeat"),
    TEXT_PROCESSING("文本处理", "text", "bi-fonts"),
    DATA_ANALYSIS("数据分析", "data", "bi-graph-up"),
    UTILITY("实用工具", "utility", "bi-tools"),
    DEVELOPMENT("开发工具", "development", "bi-code-slash");
    
    private final String displayName;
    private final String code;
    private final String icon;
    
    ToolCategory(String displayName, String code, String icon) {
        this.displayName = displayName;
        this.code = code;
        this.icon = icon;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getIcon() {
        return icon;
    }
}