package com.example.imagetools.repository;

import com.example.imagetools.model.ToolEntity;
import com.example.imagetools.core.ToolCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 工具数据访问接口
 */
@Repository
public interface ToolRepository extends JpaRepository<ToolEntity, Long> {
    
    /**
     * 根据分类查找工具
     * 
     * @param category 分类
     * @return 工具列表
     */
    List<ToolEntity> findByCategory(ToolCategory category);
    
    /**
     * 根据名称或描述搜索工具
     * 
     * @param keyword 关键词
     * @return 工具列表
     */
    @Query("SELECT t FROM ToolEntity t WHERE LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<ToolEntity> findByNameContainingOrDescriptionContaining(@Param("keyword") String keyword);
    
    /**
     * 根据ID查找工具
     * 
     * @param id 工具ID
     * @return 工具
     */
    ToolEntity findByToolId(String id);
    
    /**
     * 检查工具ID是否存在
     * 
     * @param id 工具ID
     * @return 是否存在
     */
    boolean existsByToolId(String id);
    
    /**
     * 根据分类和启用状态查找工具
     * 
     * @param category 分类
     * @param enabled 是否启用
     * @return 工具列表
     */
    List<ToolEntity> findByCategoryAndEnabled(ToolCategory category, boolean enabled);
    
    /**
     * 查找所有启用的工具
     * 
     * @return 工具列表
     */
    List<ToolEntity> findByEnabledTrue();
    
    /**
     * 根据名称、描述和启用状态搜索工具
     * 
     * @param keyword 关键词
     * @param enabled 是否启用
     * @return 工具列表
     */
    @Query("SELECT t FROM ToolEntity t WHERE t.enabled = :enabled AND (LOWER(t.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<ToolEntity> findByNameContainingOrDescriptionContainingAndEnabled(@Param("keyword") String keyword, @Param("enabled") boolean enabled);
}