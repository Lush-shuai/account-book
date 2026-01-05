package com.app.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("settings")
public class Settings extends BaseEntity {

    private Long userId;
    private String theme;
    private String language;
    private Boolean reminderEnabled;
    private String reminderTime;
}
