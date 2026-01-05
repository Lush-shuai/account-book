package com.app.account.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class AccountUpdateRequest {
    @NotNull(message = "账户ID不能为空")
    private Long id;

    @NotBlank(message = "账户名称不能为空")
    private String name;

    @NotBlank(message = "账户类型不能为空")
    private String type; // cash, bank, alipay, wechat, credit, other

    @NotNull(message = "余额不能为空")
    private BigDecimal balance;

    private Integer isDefault; // 0-否, 1-是
}
