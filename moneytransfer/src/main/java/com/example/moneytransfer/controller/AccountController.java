package com.example.moneytransfer.controller;

import com.example.moneytransfer.entity.Account;
import com.example.moneytransfer.entity.TransactionType;
import com.example.moneytransfer.service.AccountService;
import com.example.moneytransfer.service.FailedTransactionService;
import com.example.moneytransfer.entity.TransactionType;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/accounts")

public class AccountController {
    private final AccountService accountService;
    private final FailedTransactionService failedTransactionService;
    public AccountController(AccountService accountService, FailedTransactionService failedTransactionService) {
        this.accountService = accountService;
        this.failedTransactionService = failedTransactionService;
    }
    record CreateAccountRequest(Long customerId, BigDecimal initialBalance) { }

    @PostMapping
    public Account create(@RequestBody CreateAccountRequest request) {
        return accountService.create(request.customerId() , request.initialBalance());
    }

    @GetMapping
    public java.util.List<Account> list() {
        return accountService.list();
    }
    @PatchMapping("/{id}/deactivate")
    public Account deactivate(@PathVariable Long id) {
        return accountService.setActive(id, false);
    }
    @PatchMapping("/{id}/activate")
    public Account activate(@PathVariable Long id) {
        return accountService.setActive(id, true);
    }
    record AmountRequest(BigDecimal amount) { }

    @PostMapping("/{id}/deposit")
    public Account deposit(@PathVariable Long id, @RequestBody AmountRequest request) {
        try{
            return accountService.deposit(id, request.amount());
        } catch (IllegalArgumentException e) {
            failedTransactionService.recordFailedSingle(
                    TransactionType.DEPOSIT, id, request.amount(), e.getMessage());
            throw e;
        }
    }

    @PostMapping("/{id}/withdraw")
    public Account withdraw(@PathVariable Long id, @RequestBody AmountRequest request) {
        try {
             return accountService.withdraw(id, request.amount());
        } catch (IllegalArgumentException e) {
            failedTransactionService.recordFailedSingle(
                    TransactionType.WITHDRAW, id, request.amount(), e.getMessage());
            throw e;
        }
    }
    @GetMapping("/{id}")
    public Account get(@PathVariable Long id) {
        return accountService.get(id);
    }

}
