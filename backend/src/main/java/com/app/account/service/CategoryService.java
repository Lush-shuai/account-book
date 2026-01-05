package com.app.account.service;

import com.app.account.dto.CategoryDTO;
import com.app.account.dto.CreateCategoryRequest;
import com.app.account.dto.UpdateCategoryRequest;

import java.util.List;

public interface CategoryService {
    
    /**
     * 创建分类
     */
    CategoryDTO createCategory(Long userId, CreateCategoryRequest request);
    
    /**
     * 获取用户分类列表
     */
    List<CategoryDTO> getCategoryList(Long userId, Integer type);
    
    /**
     * 获取分类详情
     */
    CategoryDTO getCategoryById(Long userId, Long categoryId);
    
    /**
     * 更新分类
     */
    CategoryDTO updateCategory(Long userId, Long categoryId, UpdateCategoryRequest request);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long userId, Long categoryId);
    
    /**
     * 批量更新分类排序
     */
    void updateSortOrder(Long userId, List<Long> categoryIds);
    
    /**
     * 初始化预设分类
     */
    void initPresetCategories(Long userId);
}
