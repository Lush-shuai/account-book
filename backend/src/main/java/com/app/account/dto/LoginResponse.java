package com.app.account.dto;

import lombok.Data;

@Data
public class LoginResponse {
    private String token;
    private UserDTO userInfo;
}
