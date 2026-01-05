package com.app.account.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 趋势数据DTO
 */
@Data
public class TrendDataDTO {
    
    /**
     * 日期或时间标签
     */
    private String date;
    
    /**
     * 收入金额
     */
    private BigDecimal income;
    
    /**
     * 支出金额
     */
    private BigDecimal expense;
    
    /**
     * 交易笔数
     */
    private Integer count;
}
