package com.app.account.controller;

import com.app.account.dto.ApiResponse;
import com.app.account.dto.CategoryDTO;
import com.app.account.dto.CreateCategoryRequest;
import com.app.account.dto.UpdateCategoryRequest;
import com.app.account.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryService categoryService;
    
    @PostMapping
    public ApiResponse<CategoryDTO> createCategory(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateCategoryRequest request) {
        CategoryDTO category = categoryService.createCategory(userId, request);
        return ApiResponse.success(category);
    }
    
    @GetMapping("/list")
    public ApiResponse<List<CategoryDTO>> getCategoryList(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) Integer type) {
        List<CategoryDTO> categories = categoryService.getCategoryList(userId, type);
        return ApiResponse.success(categories);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<CategoryDTO> getCategoryById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        CategoryDTO category = categoryService.getCategoryById(userId, id);
        return ApiResponse.success(category);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<CategoryDTO> updateCategory(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @RequestBody UpdateCategoryRequest request) {
        CategoryDTO category = categoryService.updateCategory(userId, id, request);
        return ApiResponse.success(category);
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCategory(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        categoryService.deleteCategory(userId, id);
        return ApiResponse.success();
    }
    
    @PutMapping("/sort")
    public ApiResponse<Void> updateSortOrder(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody List<Long> categoryIds) {
        categoryService.updateSortOrder(userId, categoryIds);
        return ApiResponse.success();
    }
    
    @PostMapping("/init")
    public ApiResponse<Void> initPresetCategories(
            @RequestHeader("X-User-Id") Long userId) {
        categoryService.initPresetCategories(userId);
        return ApiResponse.success();
    }
}
