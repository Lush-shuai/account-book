package com.app.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("budget")
public class Budget extends BaseEntity {

    private Long userId;
    private Long categoryId;
    private BigDecimal amount;
    private String month;
}
