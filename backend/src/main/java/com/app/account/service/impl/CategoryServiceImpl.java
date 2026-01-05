package com.app.account.service.impl;

import com.app.account.dto.CategoryDTO;
import com.app.account.dto.CreateCategoryRequest;
import com.app.account.dto.UpdateCategoryRequest;
import com.app.account.entity.Category;
import com.app.account.common.exception.BusinessException;
import com.app.account.mapper.CategoryMapper;
import com.app.account.service.CategoryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    
    private final CategoryMapper categoryMapper;
    
    @Override
    @Transactional
    public CategoryDTO createCategory(Long userId, CreateCategoryRequest request) {
        // 检查分类名称是否已存在
        Long count = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .eq(Category::getName, request.getName())
                .eq(Category::getType, request.getType())
        );
        
        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }
        
        Category category = new Category();
        category.setUserId(userId);
        category.setName(request.getName());
        category.setType(request.getType());
        category.setIcon(request.getIcon());
        category.setColor(request.getColor());
        category.setIsPreset(0); // 自定义分类
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        
        // 设置排序号
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        } else {
            // 获取当前最大排序号
            Integer maxSort = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                    .eq(Category::getUserId, userId)
                    .eq(Category::getType, request.getType())
                    .orderByDesc(Category::getSortOrder)
                    .last("LIMIT 1")
            ).stream()
             .map(Category::getSortOrder)
             .findFirst()
             .orElse(0);
            category.setSortOrder(maxSort + 1);
        }
        
        categoryMapper.insert(category);
        return convertToDTO(category);
    }
    
    @Override
    public List<CategoryDTO> getCategoryList(Long userId, Integer type) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
            .eq(Category::getUserId, userId)
            .orderByAsc(Category::getSortOrder);
        
        if (type != null) {
            wrapper.eq(Category::getType, type);
        }
        
        List<Category> categories = categoryMapper.selectList(wrapper);
        return categories.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public CategoryDTO getCategoryById(Long userId, Long categoryId) {
        Category category = categoryMapper.selectOne(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getId, categoryId)
                .eq(Category::getUserId, userId)
        );
        
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        return convertToDTO(category);
    }
    
    @Override
    @Transactional
    public CategoryDTO updateCategory(Long userId, Long categoryId, UpdateCategoryRequest request) {
        Category category = categoryMapper.selectOne(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getId, categoryId)
                .eq(Category::getUserId, userId)
        );
        
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 检查是否是预设分类（预设分类可以修改图标和颜色，但不能修改名称）
        if (category.getIsPreset() == 1 && request.getName() != null) {
            throw new BusinessException("预设分类不能修改名称");
        }
        
        // 如果修改名称，检查是否重复
        if (request.getName() != null && !request.getName().equals(category.getName())) {
            Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>()
                    .eq(Category::getUserId, userId)
                    .eq(Category::getName, request.getName())
                    .eq(Category::getType, category.getType())
                    .ne(Category::getId, categoryId)
            );
            
            if (count > 0) {
                throw new BusinessException("分类名称已存在");
            }
            category.setName(request.getName());
        }
        
        if (request.getIcon() != null) {
            category.setIcon(request.getIcon());
        }
        if (request.getColor() != null) {
            category.setColor(request.getColor());
        }
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.updateById(category);
        
        return convertToDTO(category);
    }
    
    @Override
    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        Category category = categoryMapper.selectOne(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getId, categoryId)
                .eq(Category::getUserId, userId)
        );
        
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        if (category.getIsPreset() == 1) {
            throw new BusinessException("预设分类不能删除");
        }
        
        // 检查是否有交易使用该分类
        Long usageCount = categoryMapper.countUsage(categoryId);
        if (usageCount > 0) {
            throw new BusinessException("该分类正在使用中，不能删除");
        }
        
        categoryMapper.deleteById(categoryId);
    }
    
    @Override
    @Transactional
    public void updateSortOrder(Long userId, List<Long> categoryIds) {
        for (int i = 0; i < categoryIds.size(); i++) {
            Long categoryId = categoryIds.get(i);
            Category category = categoryMapper.selectOne(
                new LambdaQueryWrapper<Category>()
                    .eq(Category::getId, categoryId)
                    .eq(Category::getUserId, userId)
            );
            
            if (category != null) {
                category.setSortOrder(i + 1);
                category.setUpdateTime(LocalDateTime.now());
                categoryMapper.updateById(category);
            }
        }
    }
    
    @Override
    @Transactional
    public void initPresetCategories(Long userId) {
        // 检查是否已初始化
        Long count = categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .eq(Category::getIsPreset, 1)
        );
        
        if (count > 0) {
            return; // 已初始化
        }
        
        List<Category> presetCategories = new ArrayList<>();
        
        // 支出类别
        String[] expenseCategories = {"餐饮", "交通", "购物", "娱乐", "医疗", "教育", "住房", "其他"};
        String[] expenseIcons = {"🍴", "🚗", "🛍️", "🎮", "🏥", "📚", "🏠", "📝"};
        String[] expenseColors = {"#FF6B6B", "#4ECDC4", "#45B7D1", "#FFA07A", "#98D8C8", "#F7DC6F", "#BB8FCE", "#95A5A6"};
        
        for (int i = 0; i < expenseCategories.length; i++) {
            Category category = new Category();
            category.setUserId(userId);
            category.setName(expenseCategories[i]);
            category.setType(1); // 支出
            category.setIcon(expenseIcons[i]);
            category.setColor(expenseColors[i]);
            category.setSortOrder(i + 1);
            category.setIsPreset(1);
            category.setCreateTime(LocalDateTime.now());
            category.setUpdateTime(LocalDateTime.now());
            presetCategories.add(category);
        }
        
        // 收入类别
        String[] incomeCategories = {"工资", "奖金", "投资", "兼职", "其他"};
        String[] incomeIcons = {"💰", "🎁", "📈", "💼", "📝"};
        String[] incomeColors = {"#2ECC71", "#27AE60", "#3498DB", "#9B59B6", "#95A5A6"};
        
        for (int i = 0; i < incomeCategories.length; i++) {
            Category category = new Category();
            category.setUserId(userId);
            category.setName(incomeCategories[i]);
            category.setType(2); // 收入
            category.setIcon(incomeIcons[i]);
            category.setColor(incomeColors[i]);
            category.setSortOrder(i + 1);
            category.setIsPreset(1);
            category.setCreateTime(LocalDateTime.now());
            category.setUpdateTime(LocalDateTime.now());
            presetCategories.add(category);
        }
        
        // 批量插入
        presetCategories.forEach(categoryMapper::insert);
    }
    
    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        BeanUtils.copyProperties(category, dto);
        
        // 获取使用次数
        Long usageCount = categoryMapper.countUsage(category.getId());
        dto.setUsageCount(usageCount);
        
        return dto;
    }
}
