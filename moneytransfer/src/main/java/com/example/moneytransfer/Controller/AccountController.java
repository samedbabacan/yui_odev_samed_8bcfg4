package com.example.moneytransfer.Controller;

import com.example.moneytransfer.entity.Account;
import com.example.moneytransfer.Service.AccountService;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/accounts")

public class AccountController {
    private final AccountService accountService;
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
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
}
