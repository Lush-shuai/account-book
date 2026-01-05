package com.app.account.service;

import com.app.account.dto.AccountDTO;
import com.app.account.dto.AccountCreateRequest;
import com.app.account.dto.AccountUpdateRequest;

import java.util.List;

public interface AccountService {
    
    /**
     * 创建账户
     */
    AccountDTO createAccount(Long userId, AccountCreateRequest request);
    
    /**
     * 获取用户账户列表
     */
    List<AccountDTO> getAccountList(Long userId);
    
    /**
     * 获取账户详情
     */
    AccountDTO getAccountById(Long userId, Long accountId);
    
    /**
     * 更新账户
     */
    AccountDTO updateAccount(Long userId, Long accountId, AccountUpdateRequest request);
    
    /**
     * 删除账户
     */
    void deleteAccount(Long userId, Long accountId);
    
    /**
     * 设置默认账户
     */
    void setDefaultAccount(Long userId, Long accountId);
    
    /**
     * 获取默认账户
     */
    AccountDTO getDefaultAccount(Long userId);
}
