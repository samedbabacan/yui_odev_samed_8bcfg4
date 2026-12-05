package com.example.moneytransfer.controller;

import com.example.moneytransfer.entity.MoneyTransaction;
import com.example.moneytransfer.service.TransactionHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
public class TransactionController {
    private final TransactionHistoryService transactionHistoryService;
    public TransactionController(TransactionHistoryService transactionHistoryService) {
        this.transactionHistoryService = transactionHistoryService;
    }
    @GetMapping("/accounts/{id}/transactions")
    public Page<MoneyTransaction> history(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return transactionHistoryService.history(id, pageable);

    }

}
