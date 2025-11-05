package com.example.imagetools.config;

import com.example.imagetools.core.Tool;
import com.example.imagetools.core.ToolRegistry;
import com.example.imagetools.model.ToolEntity;
import com.example.imagetools.service.ToolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 数据初始化器 - 在应用启动时初始化工具数据
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private ToolService toolService;
    
    @Autowired
    private ToolRegistry toolRegistry;
    
    @Override
    public void run(String... args) throws Exception {
        // 检查是否已有工具数据
        List<ToolEntity> existingTools = toolService.getAllTools();
        
        if (existingTools.isEmpty()) {
            // 如果没有工具数据，从ToolRegistry中注册的工具创建实体
            List<Tool> registeredTools = toolRegistry.getAllTools();
            
            for (Tool tool : registeredTools) {
                ToolEntity entity = new ToolEntity();
                entity.setToolId(tool.getId());
                entity.setName(tool.getName());
                entity.setDescription(tool.getDescription());
                entity.setIcon(tool.getIcon());
                entity.setCategory(tool.getCategory());
                entity.setVersion(tool.getVersion());
                entity.setRoute(tool.getRoute());
                entity.setEnabled(tool.isAvailable());
                
                toolService.saveTool(entity);
            }
            
            System.out.println("已初始化 " + registeredTools.size() + " 个工具到数据库");
        } else {
            System.out.println("工具数据已存在，跳过初始化");
        }
    }
}