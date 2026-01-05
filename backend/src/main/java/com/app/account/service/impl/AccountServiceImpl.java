package com.app.account.service.impl;

import com.app.account.dto.AccountDTO;
import com.app.account.dto.AccountCreateRequest;
import com.app.account.dto.AccountUpdateRequest;
import com.app.account.entity.Account;
import com.app.account.common.exception.BusinessException;
import com.app.account.mapper.AccountMapper;
import com.app.account.service.AccountService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    
    private final AccountMapper accountMapper;
    
    private static final int MAX_ACCOUNT_COUNT = 10;
    
    @Override
    @Transactional
    public AccountDTO createAccount(Long userId, AccountCreateRequest request) {
        // 检查账户数量上限
        Long count = accountMapper.selectCount(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId)
        );
        
        if (count >= MAX_ACCOUNT_COUNT) {
            throw new BusinessException("账户数量已达上限，请先删除不需要的账户");
        }
        
        // 检查账户名称是否已存在
        Long nameCount = accountMapper.selectCount(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId)
                .eq(Account::getName, request.getName())
        );
        
        if (nameCount > 0) {
            throw new BusinessException("账户名称已存在");
        }
        
        Account account = new Account();
        account.setUserId(userId);
        account.setName(request.getName());
        account.setType(request.getType());
        account.setBalance(request.getBalance() != null ? request.getBalance() : BigDecimal.ZERO);
        account.setIsDefault(request.getIsDefault() != null ? request.getIsDefault() : 0);
        account.setCreateTime(LocalDateTime.now());
        account.setUpdateTime(LocalDateTime.now());
        
        // 如果设置为默认账户,取消其他账户的默认状态
        if (account.getIsDefault() == 1) {
            accountMapper.update(null,
                new LambdaUpdateWrapper<Account>()
                    .eq(Account::getUserId, userId)
                    .set(Account::getIsDefault, 0)
            );
        }
        
        accountMapper.insert(account);
        return convertToDTO(account);
    }
    
    @Override
    public List<AccountDTO> getAccountList(Long userId) {
        List<Account> accounts = accountMapper.selectList(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId)
                .orderByDesc(Account::getIsDefault)
                .orderByDesc(Account::getCreateTime)
        );
        
        return accounts.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    @Override
    public AccountDTO getAccountById(Long userId, Long accountId) {
        Account account = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getId, accountId)
                .eq(Account::getUserId, userId)
        );
        
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        return convertToDTO(account);
    }
    
    @Override
    @Transactional
    public AccountDTO updateAccount(Long userId, Long accountId, AccountUpdateRequest request) {
        Account account = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getId, accountId)
                .eq(Account::getUserId, userId)
        );
        
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 检查账户名称是否已存在
        if (!account.getName().equals(request.getName())) {
            Long nameCount = accountMapper.selectCount(
                new LambdaQueryWrapper<Account>()
                    .eq(Account::getUserId, userId)
                    .eq(Account::getName, request.getName())
                    .ne(Account::getId, accountId)
            );
            
            if (nameCount > 0) {
                throw new BusinessException("账户名称已存在");
            }
        }
        
        account.setName(request.getName());
        account.setType(request.getType());
        account.setBalance(request.getBalance());
        account.setUpdateTime(LocalDateTime.now());
        
        // 如果设置为默认账户,取消其他账户的默认状态
        if (request.getIsDefault() != null && request.getIsDefault() == 1 && account.getIsDefault() != 1) {
            accountMapper.update(null,
                new LambdaUpdateWrapper<Account>()
                    .eq(Account::getUserId, userId)
                    .set(Account::getIsDefault, 0)
            );
            account.setIsDefault(1);
        } else if (request.getIsDefault() != null) {
            account.setIsDefault(request.getIsDefault());
        }
        
        accountMapper.updateById(account);
        return convertToDTO(account);
    }
    
    @Override
    @Transactional
    public void deleteAccount(Long userId, Long accountId) {
        Account account = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getId, accountId)
                .eq(Account::getUserId, userId)
        );
        
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 检查账户余额是否为0
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException("账户余额不为0，无法删除");
        }
        
        // TODO: 检查是否有关联的交易记录
        // 暂时简化处理，后续实现交易功能时再完善
        
        accountMapper.deleteById(accountId);
    }
    
    @Override
    @Transactional
    public void setDefaultAccount(Long userId, Long accountId) {
        Account account = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getId, accountId)
                .eq(Account::getUserId, userId)
        );
        
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 取消其他账户的默认状态
        accountMapper.update(null,
            new LambdaUpdateWrapper<Account>()
                .eq(Account::getUserId, userId)
                .set(Account::getIsDefault, 0)
        );
        
        // 设置当前账户为默认
        account.setIsDefault(1);
        account.setUpdateTime(LocalDateTime.now());
        accountMapper.updateById(account);
    }
    
    @Override
    public AccountDTO getDefaultAccount(Long userId) {
        Account account = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getUserId, userId)
                .eq(Account::getIsDefault, 1)
        );
        
        if (account == null) {
            // 如果没有默认账户，返回第一个账户
            account = accountMapper.selectOne(
                new LambdaQueryWrapper<Account>()
                    .eq(Account::getUserId, userId)
                    .orderByDesc(Account::getCreateTime)
                    .last("LIMIT 1")
            );
        }
        
        return account != null ? convertToDTO(account) : null;
    }
    
    private AccountDTO convertToDTO(Account account) {
        AccountDTO dto = new AccountDTO();
        BeanUtils.copyProperties(account, dto);
        return dto;
    }
}
