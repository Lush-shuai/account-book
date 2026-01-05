package com.app.account.controller;

import com.app.account.dto.ApiResponse;
import com.app.account.dto.TransactionDTO;
import com.app.account.dto.TransactionCreateRequest;
import com.app.account.dto.TransactionUpdateRequest;
import com.app.account.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/transaction")
@RequiredArgsConstructor
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @PostMapping
    public ApiResponse<TransactionDTO> createTransaction(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody TransactionCreateRequest request) {
        TransactionDTO transaction = transactionService.createTransaction(userId, request);
        return ApiResponse.success(transaction);
    }
    
    @GetMapping("/list")
    public ApiResponse<List<TransactionDTO>> getTransactionList(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId) {
        List<TransactionDTO> transactions = transactionService.getTransactionList(userId, type, startDate, endDate, keyword, categoryId);
        return ApiResponse.success(transactions);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<TransactionDTO> getTransactionById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        TransactionDTO transaction = transactionService.getTransactionById(userId, id);
        return ApiResponse.success(transaction);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<TransactionDTO> updateTransaction(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody TransactionUpdateRequest request) {
        TransactionDTO transaction = transactionService.updateTransaction(userId, id, request);
        return ApiResponse.success(transaction);
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteTransaction(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        transactionService.deleteTransaction(userId, id);
        return ApiResponse.success();
    }
}
