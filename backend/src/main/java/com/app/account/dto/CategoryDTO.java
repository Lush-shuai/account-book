package com.app.account.dto;

import lombok.Data;

@Data
public class CategoryDTO {
    private Long id;
    private String name;
    private Integer type; // 1-支出，2-收入
    private String icon;
    private String color;
    private Integer sortOrder;
    private Integer isPreset; // 0-自定义，1-预设
    private Long usageCount; // 使用次数
}
