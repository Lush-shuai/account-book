package com.app.account.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionCreateRequest {
    @NotBlank(message = "交易类型不能为空")
    private String type; // income, expense, transfer

    private Long categoryId; // 转账时可为空

    @NotNull(message = "账户不能为空")
    private Long accountId;

    private Long toAccountId; // 转账时必填

    @NotNull(message = "金额不能为空")
    private BigDecimal amount;

    private String remark;

    @NotNull(message = "交易日期不能为空")
    private LocalDate transactionDate;
}
