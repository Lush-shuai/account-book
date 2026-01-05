package com.app.account.controller;

import com.app.account.dto.ApiResponse;
import com.app.account.dto.LoginRequest;
import com.app.account.dto.LoginResponse;
import com.app.account.dto.UpdateUserRequest;
import com.app.account.dto.UserDTO;
import com.app.account.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ApiResponse.success(response);
    }

    @GetMapping("/info")
    public ApiResponse<UserDTO> getUserInfo(@RequestHeader("X-User-Id") Long userId) {
        UserDTO userDTO = userService.getUserInfo(userId);
        return ApiResponse.success(userDTO);
    }

    @PutMapping("/info")
    public ApiResponse<UserDTO> updateUserInfo(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody UpdateUserRequest request) {
        UserDTO userDTO = userService.updateUserInfo(userId, request);
        return ApiResponse.success(userDTO);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("X-User-Id") Long userId) {
        userService.logout(userId);
        return ApiResponse.success();
    }
}
