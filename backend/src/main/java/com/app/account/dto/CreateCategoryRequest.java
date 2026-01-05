package com.app.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class CreateCategoryRequest {
    @NotBlank(message = "分类名称不能为空")
    private String name;
    
    @NotNull(message = "分类类型不能为空")
    private Integer type; // 1-支出，2-收入
    
    @NotBlank(message = "图标不能为空")
    private String icon;
    
    @NotBlank(message = "颜色不能为空")
    private String color;
    
    private Integer sortOrder;
}
