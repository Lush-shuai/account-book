package com.app.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("category")
public class Category extends BaseEntity {

    private Long userId;
    private String name;
    private Integer type; // 1-支出，2-收入
    private String icon;
    private String color;
    private Integer sortOrder;
    private Integer isPreset; // 0-自定义，1-预设
}
