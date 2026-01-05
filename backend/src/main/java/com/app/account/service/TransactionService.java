package com.app.account.service;

import com.app.account.dto.TransactionDTO;
import com.app.account.dto.TransactionCreateRequest;
import com.app.account.dto.TransactionUpdateRequest;

import java.time.LocalDate;
import java.util.List;

public interface TransactionService {
    
    /**
     * 创建交易
     */
    TransactionDTO createTransaction(Long userId, TransactionCreateRequest request);
    
    /**
     * 获取交易列表
     */
    List<TransactionDTO> getTransactionList(Long userId, String type, LocalDate startDate, LocalDate endDate, String keyword, Long categoryId);
    
    /**
     * 获取交易详情
     */
    TransactionDTO getTransactionById(Long userId, Long transactionId);
    
    /**
     * 更新交易
     */
    TransactionDTO updateTransaction(Long userId, Long transactionId, TransactionUpdateRequest request);
    
    /**
     * 删除交易
     */
    void deleteTransaction(Long userId, Long transactionId);
}
