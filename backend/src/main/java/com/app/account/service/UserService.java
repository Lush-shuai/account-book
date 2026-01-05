package com.app.account.service;

import com.app.account.dto.LoginRequest;
import com.app.account.dto.LoginResponse;
import com.app.account.dto.UpdateUserRequest;
import com.app.account.dto.UserDTO;

public interface UserService {
    LoginResponse login(LoginRequest request);
    UserDTO getUserInfo(Long userId);
    UserDTO updateUserInfo(Long userId, UpdateUserRequest request);
    void logout(Long userId);
}
