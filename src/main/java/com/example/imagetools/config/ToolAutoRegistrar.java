package com.example.imagetools.config;

import com.example.imagetools.core.Tool;
import com.example.imagetools.core.ToolRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 工具自动注册器 - 在应用启动时自动注册所有工具
 */
@Component
public class ToolAutoRegistrar implements ApplicationListener<ContextRefreshedEvent> {
    
    @Autowired
    private ToolRegistry toolRegistry;
    
    @Autowired(required = false)
    private List<Tool> tools;
    
    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        if (tools != null) {
            for (Tool tool : tools) {
                toolRegistry.registerTool(tool);
                System.out.println("Registered tool: " + tool.getName() + " (" + tool.getId() + ")");
            }
        }
    }
}