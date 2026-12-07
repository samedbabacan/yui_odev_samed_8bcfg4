package com.example.moneytransfer.controller;

import com.example.moneytransfer.dto.TransactionResponse;
import com.example.moneytransfer.entity.MoneyTransaction;
import com.example.moneytransfer.service.TransactionHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import com.example.moneytransfer.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springdoc.core.annotations.ParameterObject;

@RestController
public class TransactionController {
    private final TransactionHistoryService transactionHistoryService;
    public TransactionController(TransactionHistoryService transactionHistoryService) {
        this.transactionHistoryService = transactionHistoryService;
    }
    @GetMapping("/accounts/{id}/transactions")
    public Page<TransactionResponse> history(
            @PathVariable Long id,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) @ParameterObject Pageable pageable) {
        return transactionHistoryService.history(id, type, startDate, endDate, minAmount, maxAmount, pageable).map(TransactionResponse::from);

    }
    @GetMapping("/transactions/{id}")
    public TransactionResponse detail(@PathVariable Long id) {
        return TransactionResponse.from(transactionHistoryService.get(id));
    }

}
