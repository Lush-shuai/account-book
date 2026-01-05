package com.app.account.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String nickname;
    private String avatar;
    private String phone;
}
