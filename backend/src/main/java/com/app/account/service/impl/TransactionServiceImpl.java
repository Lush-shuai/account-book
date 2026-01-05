package com.app.account.service.impl;

import com.app.account.dto.TransactionDTO;
import com.app.account.dto.TransactionCreateRequest;
import com.app.account.dto.TransactionUpdateRequest;
import com.app.account.entity.Account;
import com.app.account.entity.Transaction;
import com.app.account.common.exception.BusinessException;
import com.app.account.mapper.AccountMapper;
import com.app.account.mapper.TransactionMapper;
import com.app.account.service.TransactionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    
    private final TransactionMapper transactionMapper;
    private final AccountMapper accountMapper;
    
    @Override
    @Transactional
    public TransactionDTO createTransaction(Long userId, TransactionCreateRequest request) {
        // 验证账户是否存在
        Account account = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getId, request.getAccountId())
                .eq(Account::getUserId, userId)
        );
        
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 转账时验证目标账户
        if ("transfer".equals(request.getType())) {
            if (request.getToAccountId() == null) {
                throw new BusinessException("转账必须指定目标账户");
            }
            
            if (request.getToAccountId().equals(request.getAccountId())) {
                throw new BusinessException("转出账户和转入账户不能相同");
            }
            
            Account toAccount = accountMapper.selectOne(
                new LambdaQueryWrapper<Account>()
                    .eq(Account::getId, request.getToAccountId())
                    .eq(Account::getUserId, userId)
            );
            
            if (toAccount == null) {
                throw new BusinessException("目标账户不存在");
            }
        }
        
        Transaction transaction = new Transaction();
        transaction.setUserId(userId);
        transaction.setType(request.getType());
        transaction.setCategoryId(request.getCategoryId());
        transaction.setAccountId(request.getAccountId());
        transaction.setToAccountId(request.getToAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setRemark(request.getRemark());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setStatus("active");
        transaction.setCreateTime(LocalDateTime.now());
        transaction.setUpdateTime(LocalDateTime.now());
        
        transactionMapper.insert(transaction);
        
        // 更新账户余额
        updateAccountBalance(transaction, null);
        
        return transactionMapper.selectDetailById(transaction.getId(), userId);
    }
    
    @Override
    public List<TransactionDTO> getTransactionList(Long userId, String type, LocalDate startDate, LocalDate endDate, String keyword, Long categoryId) {
        return transactionMapper.selectListWithDetails(userId, type, startDate, endDate, keyword, categoryId);
    }
    
    @Override
    public TransactionDTO getTransactionById(Long userId, Long transactionId) {
        TransactionDTO transaction = transactionMapper.selectDetailById(transactionId, userId);
        
        if (transaction == null) {
            throw new BusinessException("交易记录不存在");
        }
        
        return transaction;
    }
    
    @Override
    @Transactional
    public TransactionDTO updateTransaction(Long userId, Long transactionId, TransactionUpdateRequest request) {
        Transaction oldTransaction = transactionMapper.selectOne(
            new LambdaQueryWrapper<Transaction>()
                .eq(Transaction::getId, transactionId)
                .eq(Transaction::getUserId, userId)
        );
        
        if (oldTransaction == null) {
            throw new BusinessException("交易记录不存在");
        }
        
        // 验证账户
        Account account = accountMapper.selectOne(
            new LambdaQueryWrapper<Account>()
                .eq(Account::getId, request.getAccountId())
                .eq(Account::getUserId, userId)
        );
        
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 转账时验证目标账户
        if ("transfer".equals(request.getType())) {
            if (request.getToAccountId() == null) {
                throw new BusinessException("转账必须指定目标账户");
            }
            
            if (request.getToAccountId().equals(request.getAccountId())) {
                throw new BusinessException("转出账户和转入账户不能相同");
            }
            
            Account toAccount = accountMapper.selectOne(
                new LambdaQueryWrapper<Account>()
                    .eq(Account::getId, request.getToAccountId())
                    .eq(Account::getUserId, userId)
            );
            
            if (toAccount == null) {
                throw new BusinessException("目标账户不存在");
            }
        }
        
        Transaction transaction = new Transaction();
        transaction.setId(transactionId);
        transaction.setType(request.getType());
        transaction.setCategoryId(request.getCategoryId());
        transaction.setAccountId(request.getAccountId());
        transaction.setToAccountId(request.getToAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setRemark(request.getRemark());
        transaction.setTransactionDate(request.getTransactionDate());
        transaction.setUpdateTime(LocalDateTime.now());
        
        // 先恢复旧交易的余额影响
        updateAccountBalance(oldTransaction, oldTransaction);
        
        // 应用新交易的余额影响
        updateAccountBalance(transaction, null);
        
        transactionMapper.updateById(transaction);
        
        return transactionMapper.selectDetailById(transactionId, userId);
    }
    
    @Override
    @Transactional
    public void deleteTransaction(Long userId, Long transactionId) {
        Transaction transaction = transactionMapper.selectOne(
            new LambdaQueryWrapper<Transaction>()
                .eq(Transaction::getId, transactionId)
                .eq(Transaction::getUserId, userId)
        );
        
        if (transaction == null) {
            throw new BusinessException("交易记录不存在");
        }
        
        // 恢复账户余额
        updateAccountBalance(transaction, transaction);
        
        // 软删除
        transaction.setStatus("deleted");
        transaction.setUpdateTime(LocalDateTime.now());
        transactionMapper.updateById(transaction);
    }
    
    /**
     * 更新账户余额
     * @param newTransaction 新交易（null表示删除）
     * @param oldTransaction 旧交易（null表示新增）
     */
    private void updateAccountBalance(Transaction newTransaction, Transaction oldTransaction) {
        // 如果是删除操作（newTransaction不为null，oldTransaction不为null）
        if (oldTransaction != null) {
            // 恢复旧交易对余额的影响
            Account account = accountMapper.selectById(oldTransaction.getAccountId());
            if (account != null) {
                BigDecimal balanceChange = calculateBalanceChange(oldTransaction, true);
                account.setBalance(account.getBalance().add(balanceChange));
                accountMapper.updateById(account);
            }
            
            // 如果是转账，恢复目标账户
            if ("transfer".equals(oldTransaction.getType()) && oldTransaction.getToAccountId() != null) {
                Account toAccount = accountMapper.selectById(oldTransaction.getToAccountId());
                if (toAccount != null) {
                    toAccount.setBalance(toAccount.getBalance().subtract(oldTransaction.getAmount()));
                    accountMapper.updateById(toAccount);
                }
            }
        }
        
        // 如果是新增或更新操作（newTransaction不为null，且不是纯删除）
        if (newTransaction != null && (oldTransaction == null || !newTransaction.getId().equals(oldTransaction.getId()))) {
            // 应用新交易对余额的影响
            Account account = accountMapper.selectById(newTransaction.getAccountId());
            if (account != null) {
                BigDecimal balanceChange = calculateBalanceChange(newTransaction, false);
                account.setBalance(account.getBalance().add(balanceChange));
                accountMapper.updateById(account);
            }
            
            // 如果是转账，更新目标账户
            if ("transfer".equals(newTransaction.getType()) && newTransaction.getToAccountId() != null) {
                Account toAccount = accountMapper.selectById(newTransaction.getToAccountId());
                if (toAccount != null) {
                    toAccount.setBalance(toAccount.getBalance().add(newTransaction.getAmount()));
                    accountMapper.updateById(toAccount);
                }
            }
        }
    }
    
    /**
     * 计算余额变化
     * @param transaction 交易
     * @param reverse 是否反向（恢复）
     */
    private BigDecimal calculateBalanceChange(Transaction transaction, boolean reverse) {
        BigDecimal amount = transaction.getAmount();
        if (reverse) {
            amount = amount.negate();
        }
        
        switch (transaction.getType()) {
            case "income":
                return reverse ? amount.negate() : amount;
            case "expense":
                return reverse ? amount : amount.negate();
            case "transfer":
                return reverse ? amount : amount.negate();
            default:
                return BigDecimal.ZERO;
        }
    }
}
