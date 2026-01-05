package com.app.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("account")
public class Account extends BaseEntity {

    private Long userId;
    private String name;
    private String type; // cash现金, bank银行卡, alipay支付宝, wechat微信, credit信用卡, other其他
    private BigDecimal balance;
    private Integer isDefault; // 0-否, 1-是
}
