package com.app.account.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 统计概览DTO
 */
@Data
public class StatisticsOverviewDTO {
    
    /**
     * 总收入
     */
    private BigDecimal totalIncome;
    
    /**
     * 总支出
     */
    private BigDecimal totalExpense;
    
    /**
     * 结余（收入-支出）
     */
    private BigDecimal balance;
    
    /**
     * 交易笔数
     */
    private Integer transactionCount;
}
