package com.app.account.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionUpdateRequest {
    @NotNull(message = "交易ID不能为空")
    private Long id;

    @NotBlank(message = "交易类型不能为空")
    private String type;

    private Long categoryId;

    @NotNull(message = "账户不能为空")
    private Long accountId;

    private Long toAccountId;

    @NotNull(message = "金额不能为空")
    private BigDecimal amount;

    private String remark;

    @NotNull(message = "交易日期不能为空")
    private LocalDate transactionDate;
}
