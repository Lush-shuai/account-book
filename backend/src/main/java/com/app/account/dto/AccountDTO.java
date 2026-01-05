package com.app.account.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountDTO {
    private Long id;
    private String name;
    private String type; // cash现金, bank银行卡, alipay支付宝, wechat微信, credit信用卡, other其他
    private BigDecimal balance;
    private Integer isDefault; // 0-否, 1-是
}
