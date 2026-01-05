package com.app.account.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionDTO {
    private Long id;
    private String type; // income, expense, transfer
    private Long categoryId;
    private String categoryName;
    private String categoryIcon;
    private String categoryColor;
    private Long accountId;
    private String accountName;
    private Long toAccountId; // 转账时使用
    private String toAccountName;
    private BigDecimal amount;
    private String remark;
    private LocalDate transactionDate;
    private String status;
}
