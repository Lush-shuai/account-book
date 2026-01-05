package com.app.account.controller;

import com.app.account.dto.AccountDTO;
import com.app.account.dto.AccountCreateRequest;
import com.app.account.dto.AccountUpdateRequest;
import com.app.account.dto.ApiResponse;
import com.app.account.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/account")
@RequiredArgsConstructor
public class AccountController {
    
    private final AccountService accountService;
    
    @PostMapping
    public ApiResponse<AccountDTO> createAccount(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody AccountCreateRequest request) {
        AccountDTO account = accountService.createAccount(userId, request);
        return ApiResponse.success(account);
    }
    
    @GetMapping("/list")
    public ApiResponse<List<AccountDTO>> getAccountList(
            @RequestHeader("X-User-Id") Long userId) {
        List<AccountDTO> accounts = accountService.getAccountList(userId);
        return ApiResponse.success(accounts);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<AccountDTO> getAccountById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        AccountDTO account = accountService.getAccountById(userId, id);
        return ApiResponse.success(account);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<AccountDTO> updateAccount(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody AccountUpdateRequest request) {
        AccountDTO account = accountService.updateAccount(userId, id, request);
        return ApiResponse.success(account);
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAccount(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        accountService.deleteAccount(userId, id);
        return ApiResponse.success();
    }
    
    @PutMapping("/{id}/default")
    public ApiResponse<Void> setDefaultAccount(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        accountService.setDefaultAccount(userId, id);
        return ApiResponse.success();
    }
    
    @GetMapping("/default")
    public ApiResponse<AccountDTO> getDefaultAccount(
            @RequestHeader("X-User-Id") Long userId) {
        AccountDTO account = accountService.getDefaultAccount(userId);
        return ApiResponse.success(account);
    }
}
