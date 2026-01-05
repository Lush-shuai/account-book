package com.app.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("transaction")
public class Transaction extends BaseEntity {

    private Long userId;
    private String type; // income收入, expense支出, transfer转账
    private Long categoryId;
    private Long accountId;
    private Long toAccountId; // 转账时使用
    private BigDecimal amount;
    private String remark;
    private LocalDate transactionDate;
    private String status; // active有效, deleted已删除
}
