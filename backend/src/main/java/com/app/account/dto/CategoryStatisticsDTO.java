package com.app.account.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 分类统计DTO
 */
@Data
public class CategoryStatisticsDTO {
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 分类图标
     */
    private String categoryIcon;
    
    /**
     * 分类颜色
     */
    private String categoryColor;
    
    /**
     * 总金额
     */
    private BigDecimal amount;
    
    /**
     * 交易笔数
     */
    private Integer count;
    
    /**
     * 占比百分比
     */
    private BigDecimal percentage;
}
